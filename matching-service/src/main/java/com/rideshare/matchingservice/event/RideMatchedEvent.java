package com.rideshare.matchingservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event published to kafka topic `ride.matched`
 * Consume by ride service to update driver status
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RideMatchedEvent {
  private String rideId;
  private String riderId;
  private String driverId;
  private Double driverLatitude;
  private Double driverLongitude;
  private Double distantToPickupKm;
}
