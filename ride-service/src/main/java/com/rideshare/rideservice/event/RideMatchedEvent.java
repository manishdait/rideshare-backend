package com.rideshare.rideservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
