package com.rideshare.locationservice.controller;

import com.rideshare.locationservice.dto.DriverLocationRequest;
import com.rideshare.locationservice.dto.NearByDriverResponse;
import com.rideshare.locationservice.service.LocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/locations")
@Slf4j
public class LocationController {

  private final LocationService locationService;

  //Driver phone (frontend) sends the location of the driver every 3 seconds
  @PostMapping("/drivers/update")
  public ResponseEntity<String> updateDriverLocation(
    @RequestBody DriverLocationRequest request
    ) {
    locationService.updateDriverLocation(request);
    return ResponseEntity.ok("Driver Location updated");
  }

  //Matching service calls this when ride is requested
  @GetMapping("/drivers/nearby")
  public ResponseEntity<List<NearByDriverResponse>> getNearbyDrivers(
    @RequestParam double latitude,
    @RequestParam double longitude,
    @RequestParam (defaultValue = "5.0") double radius
  ) {
    return ResponseEntity.ok(locationService.findNearbyDrivers(latitude, longitude, radius));
  }

  //When driver goes offline
  @DeleteMapping("/drivers/{driverId}")
  public ResponseEntity<String> removeDriver(@PathVariable String driverId) {
    locationService.removeDriverById(driverId);
    return ResponseEntity.ok("Driver removed successfully");
  }
}
