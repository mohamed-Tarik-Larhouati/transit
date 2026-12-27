package com.example.transportservice.vehicle.assignment.controller;
import com.example.transportservice.vehicle.assignment.repository.VehicleAssignmentRepository;
import com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus;
import com.example.transportservice.vehicle.assignment.dto.VehicleAssignmentResponse;
import com.example.transportservice.scheduling.dto.*;
import com.example.transportservice.scheduling.service.TripService;
import com.example.transportservice.scheduling.domain.TripStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.util.*;
@RestController @RequestMapping("/api/v1/driver")
public class DriverPortalController {
 private final VehicleAssignmentRepository assignments; private final TripService trips; private final com.example.transportservice.scheduling.repository.TripRepository tripRepo;
 public DriverPortalController(VehicleAssignmentRepository assignments,TripService trips,com.example.transportservice.scheduling.repository.TripRepository tripRepo){this.assignments=assignments;this.trips=trips;this.tripRepo=tripRepo;}
 @GetMapping("/assignments") @Transactional(readOnly=true)
 public List<VehicleAssignmentResponse> mine(@AuthenticationPrincipal Jwt jwt){return assignments.findByDriverId(Long.valueOf(jwt.getSubject())).stream().map(VehicleAssignmentResponse::from).toList();}
 @PatchMapping("/trips/{id}/status") @Transactional
 public TripResponse status(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@Valid @RequestBody UpdateTripStatusRequest req){
  tripRepo.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Trip not found"));
  if(assignments.findByTrip_Id(id).stream().noneMatch(a->Objects.equals(a.getDriverId(),Long.valueOf(jwt.getSubject())) && a.getStatus()==VehicleAssignmentStatus.ACTIVE))
    throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Trip is not assigned to you");
  if(!Set.of(TripStatus.IN_PROGRESS,TripStatus.COMPLETED,TripStatus.DELAYED).contains(req.status())) throw new IllegalArgumentException("Invalid driver status");
  return trips.changeTripStatus(id,req.status());
 }
}
