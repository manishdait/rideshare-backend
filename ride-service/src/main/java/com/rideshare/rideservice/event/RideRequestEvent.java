package com.rideshare.rideservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RideRequestEvent {
  private String rideId;
  private String riderId;
  private Double pickupLatitude;
  private Double pickupLongitude;
  private String pickupAddress;
  private Double dropLatitude;
  private Double dropLongitude;
  private String dropAddress;
}
