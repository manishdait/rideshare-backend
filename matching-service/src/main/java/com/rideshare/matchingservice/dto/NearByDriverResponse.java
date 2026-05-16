package com.rideshare.matchingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response receive from location service
 * When querying for nearby driver
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NearByDriverResponse {
  private String driverId;
  private Double latitude;
  private Double longitude;
  private Double distanceInKm;
}
