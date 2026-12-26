package com.rideshare.locationservice.service;

import com.rideshare.locationservice.dto.DriverLocationRequest;
import com.rideshare.locationservice.dto.NearByDriverResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class LocationService {

  private final RedisTemplate<String, String> redisTemplate;
  private static final String DRIVER_GEO_KEY = "drivers:locations";

  public void updateDriverLocation(DriverLocationRequest request) {
    log.info("Updating location for driver: {}", request.getDriverId());

    Point driverPoint = new Point(
      request.getLongitude(),
      request.getLatitude()
    );

    redisTemplate.opsForGeo().add(DRIVER_GEO_KEY, driverPoint, request.getDriverId());

    log.info("Location updated for driver: {}", request.getDriverId());
  }


  public List<NearByDriverResponse> findNearbyDrivers(double latitude, double longitude, double radius) {

    log.info("Finding nearby drivers near lat: {}, long: {} withing {}km", latitude, longitude, radius);

    Circle searchArea = new Circle(
      new Point(longitude, latitude),
      new Distance(radius, Metrics.KILOMETERS)
    );

    GeoResults<RedisGeoCommands.GeoLocation<String>> result = redisTemplate.opsForGeo().radius(DRIVER_GEO_KEY, searchArea,
      RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
        .includeCoordinates()
        .includeDistance()
        .sortAscending()
        .limit(10)
    );

    List<NearByDriverResponse> nearByDriverResponse = new ArrayList<>();

    if(result != null) {
      result.getContent().forEach(x -> {
        RedisGeoCommands.GeoLocation<String> location = x.getContent();
        nearByDriverResponse.add(new NearByDriverResponse(location.getName(),
          location.getPoint().getY(),
          location.getPoint().getX(),
          x.getDistance().getValue()));
      });
    }

    log.info("found {} drivers nearby", nearByDriverResponse.size());
    return nearByDriverResponse;
  }


  public void removeDriverById(String driverId) {
    log.info("Removing driver: {}", driverId);
    redisTemplate.opsForGeo().remove(DRIVER_GEO_KEY, driverId);
  }
}
