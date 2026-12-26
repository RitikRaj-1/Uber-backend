package com.rideshare.rideservice.service;

import com.rideshare.rideservice.event.RideMatchedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideEventConsumer {

  private final RideService rideService;

  /**
   * listens to ride.requested kafka topic.
   * triggered everytime Ride service published a new ride request
   */

  @KafkaListener(topics = "ride.matched", groupId = "ride-service-group")
  public void consumeRideRequestedEvent(RideMatchedEvent event) {
    try {
      rideService.updateRideWithRider(event.getRideId(), event.getDriverId());
    } catch (Exception e) {
      log.error("Error processing ride request: {} - {}", event.getRideId(), e.getMessage());
      //In production sent to dead letter queue to retry
    }
  }
}
