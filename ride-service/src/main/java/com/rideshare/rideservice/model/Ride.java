package com.rideshare.rideservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "rides")
public class Ride {
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private String id;

  @Column(nullable = false)
  private String riderId;

  private String driverId;

  @Column(nullable = false)
  private Double pickupLatitude;

  @Column(nullable = false)
  private Double pickupLongitude;

  @Column(nullable = false)
  private String pickupAddress;

  @Column(nullable = false)
  private Double dropLatitude;

  @Column(nullable = false)
  private Double dropLongitude;

  @Column(nullable = false)
  private String dropAddress;

  @Enumerated(EnumType.STRING)
  private RideStatus status;

  private Double estimatedFee;
  private Double actualFee;

  @CreationTimestamp
  private LocalDateTime createdAt;

  @UpdateTimestamp
  private LocalDateTime updatedAt;
  private LocalDateTime startedAt;
  private LocalDateTime completedAt;
}
