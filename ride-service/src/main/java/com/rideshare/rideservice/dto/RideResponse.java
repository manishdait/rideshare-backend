package com.rideshare.rideservice.dto;

import com.rideshare.rideservice.model.RideStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RideResponse {
  private String id;
  private String riderId;
  private String driverId;
  private Double pickupLatitude;
  private Double pickupLongitude;
  private String pickupAddress;
  private Double dropLatitude;
  private Double dropLongitude;
  private String dropAddress;
  private RideStatus status;
  private Double estimatedFee;
  private Double actualFee;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private LocalDateTime startedAt;
  private LocalDateTime completedAt;
}
