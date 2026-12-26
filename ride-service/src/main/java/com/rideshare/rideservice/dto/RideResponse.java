package com.rideshare.rideservice.dto;

import com.rideshare.rideservice.modal.RideStatus;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RideResponse {

  private String id;


  private String riderId;


  private String driverId;


  private double pickupLatitude;


  private double pickupLongitude;


  private String pickUpAddress;


  private double dropLatitude;


  private double dropLongitude;


  private String dropAddress;

  //Ride status tracks the lifecycle
  private RideStatus status;

  //Fare details
  private double estimatedFare;
  private double actualFare;

  //Timestamp
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private LocalDateTime startedAt;
  private LocalDateTime completedAt;
}
