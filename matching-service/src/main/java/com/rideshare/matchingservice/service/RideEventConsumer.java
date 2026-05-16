package com.rideshare.matchingservice.service;

import com.rideshare.matchingservice.event.RideRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RideEventConsumer {
  private final MatchingService matchingService;

  /**
   * RideService -> Kafka(ride.requested) -> RideEventConsumer -> MatchingService
   */
  @KafkaListener(
    topics = "ride.requested",
    groupId = "matching-service-group"
  )
  public void consumeRideRequestEvent(RideRequestedEvent event) {
    try {
      matchingService.matchedDriverForRide(event);
    } catch (Exception e) {
      log.error("Error processing ride request: {} - {}", event.getRideId(), e.getMessage());
      // TODO: Send to dead letter queue to retry.
    }
  }
}
