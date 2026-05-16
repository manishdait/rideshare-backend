package com.rideshare.rideservice.controller;

import com.rideshare.rideservice.dto.RideRequest;
import com.rideshare.rideservice.dto.RideResponse;
import com.rideshare.rideservice.service.RideService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rides")
@RequiredArgsConstructor
@Slf4j
public class RideController {
  private final RideService rideService;

  /**
   * Request for new ride
   */
  @PostMapping("/request")
  public ResponseEntity<RideResponse> requestRide(@Valid @RequestBody RideRequest request) {
    log.info("Ride request received from rider: {}", request.getRiderId());
    return ResponseEntity.status(HttpStatus.CREATED).body(rideService.createRide(request));
  }

  @GetMapping("/{rideId}")
  public ResponseEntity<RideResponse> getRideById(@PathVariable("rideId") String rideId) {
    return ResponseEntity.ok(rideService.findRideById(rideId));
  }

  @GetMapping("/rider/{riderId}")
  public ResponseEntity<List<RideResponse>> getRideByRiderId(@PathVariable("riderId") String riderId) {
    return ResponseEntity.ok(rideService.findRideByRiderId(riderId));
  }

  /**
   * Driver starts the ride
   */
  @PutMapping("/{rideId}/start")
  public ResponseEntity<RideResponse> startRide(@PathVariable("rideId") String rideId) {
    return ResponseEntity.ok(rideService.startRide(rideId));
  }

  /**
   * Driver complete the ride
   */
  @PutMapping("/{rideId}/complete")
  public ResponseEntity<RideResponse> completeRide(@PathVariable("rideId") String rideId) {
    return ResponseEntity.ok(rideService.completeRide(rideId));
  }

  /**
   * Driver canceled the ride
   */
  @PutMapping("/{rideId}/canceled")
  public ResponseEntity<RideResponse> canceledRide(@PathVariable("rideId") String rideId) {
    return ResponseEntity.ok(rideService.canceledRide(rideId));
  }
}
