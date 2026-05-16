package com.rideshare.rideservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RideRequest {
  @NotBlank(message = "riderId is required")
  private String riderId;

  @NotNull(message = "pickupLatitude is required")
  private Double pickupLatitude;

  @NotNull(message = "pickupLongitude is required")
  private Double pickupLongitude;

  @NotBlank(message = "pickupAddress is required")
  private String pickupAddress;

  @NotNull(message = "dropLatitude is required")
  private Double dropLatitude;

  @NotNull(message = "dropLongitude is required")
  private Double dropLongitude;

  @NotBlank(message = "dropAddress is required")
  private String dropAddress;
}
