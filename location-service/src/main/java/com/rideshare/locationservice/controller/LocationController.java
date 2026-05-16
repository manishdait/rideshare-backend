package com.rideshare.locationservice.controller;

import com.rideshare.locationservice.dto.DriverLocationRequest;
import com.rideshare.locationservice.dto.NearByDriverResponse;
import com.rideshare.locationservice.service.LocationService;
import jakarta.websocket.server.PathParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
@Slf4j
public class LocationController {
  private final LocationService locationService;

  /**
   * Updates driver location every based on driverId
   */
  @PostMapping("/drivers/update")
  public ResponseEntity<String> updateDriverLocation(@RequestBody DriverLocationRequest request) {
    locationService.updateDriverLocation(request);
    return ResponseEntity.ok("Driver location updated");
  }

  /**
   * Matching drivers to find nearby drivers
   */
  @GetMapping("/drivers/nearby")
  public ResponseEntity<List<NearByDriverResponse>> getNearByDrivers(
    @RequestParam Double latitude, @RequestParam Double longitude, @RequestParam(defaultValue = "5.0") Double radius
  ) {
    return ResponseEntity.ok(locationService.findNearByDrivers(latitude, longitude, radius));
  }

  /**
   * Remove driver when offline
   */
  @DeleteMapping("/drivers")
  public ResponseEntity<String> removeDriver(@PathParam("driverId") String driverId) {
    locationService.removeDriver(driverId);
    return ResponseEntity.ok("Driver removed");
  }
}
