package com.rideshare.rideservice.modal;

/**
 * REQUESTED -> MATCHING -> ACCEPTED -> DRIVER_ARRIVING -> RIDE_STARTED -> COMPLETED
 * CANCELLED (can happen at any stage)
 */
public enum RideStatus {
  REQUESTED,
  MATCHING,
  ACCEPTED,
  DRIVER_ARRIVING,
  RIDE_STARTED,
  COMPLETED,
  CANCELLED
}
