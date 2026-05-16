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
@RequiredArgsConstructor
@Slf4j
public class LocationService {
  private static final String DRIVER_GEO_KEY = "drivers:location";
  private final RedisTemplate<String, String> redisTemplate;

  /**
   * Update driver location in redis
   */
  public void updateDriverLocation(DriverLocationRequest request) {
    log.info("Updating location for driver: {}", request.getDriverId());

    // longitude then latitude
    Point driverPoint = new Point(
      request.getLongitude(),
      request.getLatitude()
    );

    redisTemplate.opsForGeo().add(DRIVER_GEO_KEY, driverPoint, request.getDriverId());
    log.info("Location updated for driver: {}", request.getDriverId());
  }

  /**
   * Match and find near-by drivers within radius.
   * Called by matching service.
   */
  public List<NearByDriverResponse> findNearByDrivers(Double latitude, Double longitude, Double radiusInKm) {
    log.info("Finding drivers near lat: {} long: {} within: {} km", latitude, longitude, radiusInKm);

    Circle searchArea = new Circle(
      new Point(longitude, latitude),
      new Distance(radiusInKm, Metrics.KILOMETERS)
    );

    GeoResults<RedisGeoCommands.GeoLocation<String>> results = redisTemplate.opsForGeo().radius(
      DRIVER_GEO_KEY,
      searchArea,
      RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
        .includeCoordinates()
        .includeDistance()
        .sortAscending()
        .limit(10)
    );

    List<NearByDriverResponse> nearByDrivers = new ArrayList<>();
    if (results != null) {
      results.getContent().forEach(result -> {
        RedisGeoCommands.GeoLocation<String> location = result.getContent();

        nearByDrivers.add(
          new NearByDriverResponse(
            location.getName(),
            location.getPoint().getY(),
            location.getPoint().getX(),
            result.getDistance().getValue()
          )
        );
      });
    }

    log.info("Found {} drivers nearby", nearByDrivers.size());
    return nearByDrivers;
  }

  /**
   * Remove drivers when they got offline
   */
  public void removeDriver(String driverId) {
    log.info("Removing driver: {}", driverId);
    redisTemplate.opsForGeo().remove(DRIVER_GEO_KEY, driverId);
  }
}
