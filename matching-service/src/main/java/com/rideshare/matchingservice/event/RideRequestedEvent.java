package com.rideshare.matchingservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event consume for kafka topic `ride.requested`
 * Publish by ride service when ride requested
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RideRequestedEvent {
  private String rideId;
  private String riderId;
  private Double pickupLatitude;
  private Double pickupLongitude;
  private String pickupAddress;
  private Double dropLatitude;
  private Double dropLongitude;
  private String dropAddress;
}
