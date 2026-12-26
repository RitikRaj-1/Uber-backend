package com.rideshare.rideservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideRequest {

  @NotNull(message = "Rider id is required")
  private String riderId;

  @NotNull(message = "PickUp latitude is required")
  private double pickupLatitude;

  @NotNull(message = "PickUp longitude is required")
  private double pickupLongitude;

  @NotNull(message = "PickUp address is required")
  private String pickUpAddress;

  @NotNull(message = "drop latitude is required")
  private double dropLatitude;

  @NotNull(message = "drop longitude is required")
  private double dropLongitude;

  @NotNull(message = "drop address is required")
  private String dropAddress;
}
