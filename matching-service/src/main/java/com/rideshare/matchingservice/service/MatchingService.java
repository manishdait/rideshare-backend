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

  private final String RIDE_MATCHED_TOPIC = "ride.matched";
  public final Double DEFAULT_SEARCH_RADIUS = 0.5;


  public void matchedDriverForRide(RideRequestedEvent event) {
    List<NearByDriverResponse> nearByDriverResponses = locationServiceClient.getNearByDrivers(
      event.getPickupLatitude(),
      event.getPickupLongitude(),
      DEFAULT_SEARCH_RADIUS
    );

    if (nearByDriverResponses.isEmpty()) {
      log.warn("No nearby driver found.");
      return;
    }

    Optional<NearByDriverResponse> bestDriver = findBestDriver(nearByDriverResponses);

    if (bestDriver.isEmpty()) {
      log.warn("Could not find better driver for ride.");
      return;
    }

    NearByDriverResponse assignedDriver = bestDriver.get();
    RideMatchedEvent rideMatchedEvent = new RideMatchedEvent(
      event.getRideId(),
      event.getRiderId(),
      assignedDriver.getDriverId(),
      assignedDriver.getLatitude(),
      assignedDriver.getLongitude(),
      assignedDriver.getDistanceInKm()
    );

    kafkaTemplate.send(RIDE_MATCHED_TOPIC, rideMatchedEvent);
    log.info("Ride matched event published");
  }

  private Optional<NearByDriverResponse> findBestDriver(List<NearByDriverResponse> nearByDrivers) {
    double distanceWeight = 0.7;
    double ratingWeight = 0.3;

    return nearByDrivers.stream()
      .max(Comparator.comparingDouble(driver -> {
        double distanceScore = 1.0 /(driver.getDistanceInKm() + 0.1);
        double mockRating = 4.0 + Math.random(); // mock rating.

        return (distanceScore * distanceWeight) + (mockRating + ratingWeight);
      }));
  }
}
