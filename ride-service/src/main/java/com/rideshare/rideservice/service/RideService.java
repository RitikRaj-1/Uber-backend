package com.rideshare.rideservice.service;

import com.rideshare.rideservice.dto.RideRequest;
import com.rideshare.rideservice.dto.RideResponse;
import com.rideshare.rideservice.event.RideRequestedEvent;
import com.rideshare.rideservice.modal.Ride;
import com.rideshare.rideservice.modal.RideStatus;
import com.rideshare.rideservice.repository.RideRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class RideService {

  private final RideRepository rideRepository;
  private final KafkaTemplate<String, RideRequestedEvent> kafkaTemplate;

  private static final String RIDE_REQUESTED_TOPIC = "ride.requested";

  public RideResponse requestRide(RideRequest request) {
    log.info("New ride request from rider: {}", request.getRiderId());

    Ride ride = Ride.builder()
      .riderId(request.getRiderId())
      .pickupLatitude(request.getPickupLatitude())
      .pickupLongitude(request.getPickupLongitude())
      .pickUpAddress(request.getPickUpAddress())
      .dropLatitude(request.getDropLatitude())
      .dropLongitude(request.getDropLongitude())
      .dropAddress(request.getDropAddress())
      .status(RideStatus.REQUESTED)
      .estimatedFare(calculateEstimateFare(request))
      .build();

    Ride saved = rideRepository.save(ride);

    RideRequestedEvent event = new RideRequestedEvent(
      saved.getId(),
      saved.getRiderId(),
      saved.getPickupLatitude(),
      saved.getPickupLongitude(),
      saved.getPickUpAddress(),
      saved.getDropLatitude(),
      saved.getDropLongitude(),
      saved.getDropAddress()
    );

    kafkaTemplate.send(RIDE_REQUESTED_TOPIC, saved.getId(), event);
    log.info("RideRequestedEvent published to kafka for ride: {}", saved.getId());

    saved.setStatus(RideStatus.MATCHING);
    rideRepository.save(saved);
    return mapToResponse(saved);
  }

  private double calculateEstimateFare(RideRequest request) {
    double lat1 = Math.toRadians(request.getPickupLatitude());
    double lat2 = Math.toRadians(request.getDropLatitude());

    double lon1 = Math.toRadians(request.getPickupLatitude());
    double lon2 = Math.toRadians(request.getDropLongitude());

    double dlat = lat2 - lat1;
    double dlon = lon2 - lon1;

    double a = Math.pow(Math.sin(dlat / 2), 2) * Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dlon / 2), 2);

    double c = 2 * Math.asin(Math.sqrt(a));
    double distanceKm = 6371 * c;

    double fare = 50 * (distanceKm * 12);
    return Math.round(fare * 100.0) / 100.0;
  }

  public void updateRideWithRider(String rideId, String driverId) {
    Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found."));
    ride.setDriverId(driverId);
    ride.setStatus(RideStatus.ACCEPTED);
    rideRepository.save(ride);
  }

  private RideResponse mapToResponse(Ride saved) {

    RideResponse response = RideResponse.builder()
      .id(saved.getId())
      .riderId(saved.getRiderId())
      .driverId(saved.getDriverId())
      .pickupLatitude(saved.getPickupLatitude())
      .pickupLongitude(saved.getPickupLongitude())
      .pickUpAddress(saved.getPickUpAddress())
      .dropLatitude(saved.getDropLatitude())
      .dropLongitude(saved.getDropLongitude())
      .dropAddress(saved.getDropAddress())
      .status(saved.getStatus())
      .estimatedFare(saved.getEstimatedFare())
      .actualFare(saved.getActualFare())
      .createdAt(saved.getCreatedAt())
      .startedAt(saved.getStartedAt())
      .completedAt(saved.getCompletedAt())
      .build();
    return response;
  }

  public RideResponse startRide(String rideId) {
    Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found."));

    if(!RideStatus.ACCEPTED.equals(ride.getStatus())) {
      throw new RuntimeException("Ride cannot be started. Current status: {}" + ride.getStatus());
    }

    ride.setStatus(RideStatus.RIDE_STARTED);
    ride.setStartedAt(LocalDateTime.now());
    rideRepository.save(ride);
    return mapToResponse(ride);
  }

  public RideResponse completeRide(String rideId) {
    Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found."));

    if(!RideStatus.RIDE_STARTED.equals(ride.getStatus())) {
      throw new RuntimeException("Ride has not started. Current status: {}" + ride.getStatus());
    }

    ride.setStatus(RideStatus.COMPLETED);
    ride.setCompletedAt(LocalDateTime.now());
    ride.setActualFare(ride.getEstimatedFare());
    rideRepository.save(ride);
    return mapToResponse(ride);
  }

  public RideResponse cancelRide(String rideId) {
    Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found."));

    ride.setStatus(RideStatus.CANCELLED);
    rideRepository.save(ride);
    return mapToResponse(ride);
  }

  public RideResponse getRideById(String rideId) {
    Ride ride = rideRepository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found."));
    return mapToResponse(ride);
  }

  public List<RideResponse> getRideByRiderId(String riderId) {
    return rideRepository.findByRiderIdOrderByCreatedAtDesc(riderId)
      .stream()
      .map(this::mapToResponse)
      .toList();
  }
}
