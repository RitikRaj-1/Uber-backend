package com.rideshare.matchingservice.service;

import com.rideshare.matchingservice.client.LocationServiceClient;
import com.rideshare.matchingservice.dto.NearByDriverResponse;
import com.rideshare.matchingservice.event.RideMatchedEvent;
import com.rideshare.matchingservice.event.RideRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class MatchingService {

  private final LocationServiceClient locationServiceClient;

  private final KafkaTemplate<String, RideMatchedEvent> kafkaTemplate;

  private static final String RIDE_MATCHED_TOPIC = "ride.matched";
  private static final double DEFAULT_SEARCH_RADIUS_KM = 5.0;

  public void matchDriverByRide(RideRequestedEvent event) {

    List<NearByDriverResponse> nearByDriverResponses = locationServiceClient.getNearbyDrivers(
      event.getPickupLatitude(),
      event.getPickupLongitude(),
      DEFAULT_SEARCH_RADIUS_KM
    );

    if(nearByDriverResponses.isEmpty()) {
      log.warn("No drivers found near ride: {}", event.getRideId());
      return;
    }

    Optional<NearByDriverResponse> bestDriver = findBestDriver(nearByDriverResponses);

    if(bestDriver.isEmpty()) {
      log.warn("No suitable driver found for this ride: {}", event.getRideId());
      return;
    }

    NearByDriverResponse assignedDriver = bestDriver.get();

    RideMatchedEvent matchedEvent = new RideMatchedEvent(
      event.getRideId(),
      event.getRiderId(),
      assignedDriver.getDriverId(),
      assignedDriver.getLatitude(),
      assignedDriver.getLongitude(),
      assignedDriver.getDistanceInKm()
    );

    kafkaTemplate.send(RIDE_MATCHED_TOPIC, event.getRideId(), matchedEvent);
    log.info("RideMatchedEvent published");
  }

  /**
   * factors -
   * distance - 70%
   * rating - 30%
   * More factors can be added like acceptance rate, etc
   *
   * Score = ((1/distance) * distanceWeight) + (rating * ratingWeight)
   *
   * @param nearByDriverResponses
   * @return
   */
  private Optional<NearByDriverResponse> findBestDriver(List<NearByDriverResponse> nearByDriverResponses) {

    double distanceWeight = 0.7;
    double ratingWeight = 0.3;

    return nearByDriverResponses.stream().max(Comparator.comparingDouble(driver -> {
      //Add 0.1 to avoid division by 0
      double distanceScore = 1.0/(driver.getDistanceInKm() + 0.1);

      //Simulated rating between 4.0 and 5.0
      double ratingScore = 4.0 + Math.random();

      return (distanceScore * distanceWeight) + (ratingScore * ratingWeight);
    }));
  }
}
