package com.rideshare.rideservice.service;

import com.rideshare.rideservice.dto.RideRequest;
import com.rideshare.rideservice.dto.RideResponse;
import com.rideshare.rideservice.event.RideRequestEvent;
import com.rideshare.rideservice.model.Ride;
import com.rideshare.rideservice.model.RideStatus;
import com.rideshare.rideservice.repository.RideRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RideService {
  private final RideRepository repository;
  private final KafkaTemplate<String, RideRequestEvent> kafkaTemplate;

  private static final String RIDE_REQUESTED_TOPIC = "ride.requested";

  public RideResponse createRide(RideRequest request) {
    log.info("New ride request from rider: {}", request.getRiderId());

    Ride ride = repository.save(
      Ride.builder()
        .riderId(request.getRiderId())
        .pickupLatitude(request.getPickupLatitude())
        .pickupLongitude(request.getPickupLongitude())
        .pickupAddress(request.getPickupAddress())
        .dropAddress(request.getDropAddress())
        .dropLatitude(request.getDropLatitude())
        .dropLongitude(request.getDropLongitude())
        .status(RideStatus.REQUESTED)
        .estimatedFee(calculateEstimateFee(request))
        .build()
    );

    RideRequestEvent event = RideRequestEvent.builder()
      .rideId(ride.getId())
      .riderId(ride.getRiderId())
      .pickupLatitude(ride.getPickupLatitude())
      .pickupLongitude(ride.getPickupLongitude())
      .pickupAddress(ride.getPickupAddress())
      .dropLatitude(ride.getDropLatitude())
      .dropLongitude(ride.getDropLongitude())
      .dropAddress(ride.getDropAddress())
      .build();

    kafkaTemplate.send(RIDE_REQUESTED_TOPIC, ride.getId(), event);
    log.info("Ride requested event published to kafka");

    ride.setStatus(RideStatus.MATCHING);
    repository.save(ride);

    return mapToResponse(ride);
  }

  public void updateRideWithDriver(String rideId, String driverId) {
    Ride ride = repository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found"));
    ride.setDriverId(driverId);
    ride.setStatus(RideStatus.ACCEPTED);
    repository.save(ride);
  }

  public RideResponse startRide(String rideId) {
    Ride ride = repository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found"));

    if (ride.getStatus() != RideStatus.ACCEPTED) {
      throw new RuntimeException("Ride can not be started, Current status is: " + ride.getStatus());
    }

    ride.setStatus(RideStatus.RIDE_STARTED);
    ride.setStartedAt(LocalDateTime.now());
    repository.save(ride);

    return mapToResponse(ride);
  }

  public RideResponse completeRide(String rideId) {
    Ride ride = repository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found"));

    if (ride.getStatus() != RideStatus.RIDE_STARTED) {
      throw new RuntimeException("Ride can not be completed, Current status is: " + ride.getStatus());
    }

    ride.setStatus(RideStatus.COMPLETED);
    ride.setCompletedAt(LocalDateTime.now());
    ride.setActualFee(ride.getEstimatedFee());
    repository.save(ride);

    return mapToResponse(ride);
  }

  public RideResponse canceledRide(String rideId) {
    Ride ride = repository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found"));
    ride.setStatus(RideStatus.CANCELED);
    repository.save(ride);

    return mapToResponse(ride);
  }

  public RideResponse findRideById(String rideId) {
    Ride ride = repository.findById(rideId).orElseThrow(() -> new RuntimeException("Ride not found"));
    return mapToResponse(ride);
  }

  public List<RideResponse> findRideByRiderId(String riderId) {
    return repository.findByRiderIdOrderByCreatedAtDesc(riderId).stream()
      .map(ride -> mapToResponse(ride))
      .collect(Collectors.toUnmodifiableList());
  }

  private Double calculateEstimateFee(RideRequest request) {
    double lat1 = Math.toRadians(request.getPickupLatitude());
    double lat2 = Math.toRadians(request.getDropLatitude());
    double lon1 = Math.toRadians(request.getPickupLongitude());
    double lon2 = Math.toRadians(request.getDropLongitude());

    double dLat = lat2 - lat1;
    double dLon = lon2 - lon1;

    double a = Math.pow(Math.sin(dLat / 2), 2) + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dLon / 2), 2);
    double c = 2 * Math.asin(Math.sqrt(a));
    double distanceKm = 6371 * c;

    double fare = 50 + (distanceKm * 12);
    return Math.round(fare * 100.0) / 100.0;
  }

  private RideResponse mapToResponse(Ride ride) {
    return new RideResponse(
      ride.getId(),
      ride.getRiderId(),
      ride.getDriverId(),
      ride.getPickupLatitude(),
      ride.getPickupLongitude(),
      ride.getPickupAddress(),
      ride.getDropLatitude(),
      ride.getDropLongitude(),
      ride.getDropAddress(),
      ride.getStatus(),
      ride.getEstimatedFee(),
      ride.getActualFee(),
      ride.getCreatedAt(),
      ride.getUpdatedAt(),
      ride.getStartedAt(),
      ride.getCompletedAt()
    );
  }
}
