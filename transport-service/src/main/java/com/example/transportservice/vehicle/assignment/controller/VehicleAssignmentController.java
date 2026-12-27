
package com.example.transportservice.vehicle.assignment.controller;

import com.example.transportservice.vehicle.assignment.dto.AssignVehicleRequest;
import com.example.transportservice.vehicle.assignment.dto.VehicleAssignmentResponse;
import com.example.transportservice.vehicle.assignment.service.VehicleAssignmentService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class VehicleAssignmentController {

    private final VehicleAssignmentService assignmentService;


    // ASSIGN A VEHICLE AND DRIVER TO A TRIP
    @PostMapping("/trips/{tripId}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleAssignmentResponse assignVehicle(
            @PathVariable UUID tripId,
            @Valid @RequestBody AssignVehicleRequest request
    ) {
        return VehicleAssignmentResponse.from(
                assignmentService.assignVehicle(
                        tripId,
                        request.vehicleId(),
                        request.driverId()
                )
        );
    }


    // RELEASE AN ASSIGNMENT
    @PatchMapping("/assignments/{assignmentId}/release")
    public VehicleAssignmentResponse releaseAssignment(
            @PathVariable UUID assignmentId
    ) {
        return VehicleAssignmentResponse.from(
                assignmentService.releaseAssignment(assignmentId)
        );
    }


    // GET ALL ASSIGNMENTS
    @GetMapping("/assignments")
    public List<VehicleAssignmentResponse> getAllAssignments() {

        return assignmentService.getAllAssignments()
                .stream()
                .map(VehicleAssignmentResponse::from)
                .toList();
    }


    // GET ASSIGNMENT BY ID
    @GetMapping("/assignments/{assignmentId}")
    public VehicleAssignmentResponse getAssignmentById(
            @PathVariable UUID assignmentId
    ) {
        return VehicleAssignmentResponse.from(
                assignmentService.getAssignmentById(assignmentId)
        );
    }


    // GET ASSIGNMENTS FOR A VEHICLE
    @GetMapping("/assignments/vehicle/{vehicleId}")
    public List<VehicleAssignmentResponse> getAssignmentsByVehicle(
            @PathVariable UUID vehicleId
    ) {
        return assignmentService.getAssignmentsByVehicle(vehicleId)
                .stream()
                .map(VehicleAssignmentResponse::from)
                .toList();
    }


    // GET ASSIGNMENTS FOR A TRIP
    @GetMapping("/assignments/trip/{tripId}")
    public List<VehicleAssignmentResponse> getAssignmentsByTrip(
            @PathVariable UUID tripId
    ) {
        return assignmentService.getAssignmentsByTrip(tripId)
                .stream()
                .map(VehicleAssignmentResponse::from)
                .toList();
    }


    // GET ALL ASSIGNMENTS FOR A DRIVER
    @GetMapping("/assignments/driver/{driverId}")
    public List<VehicleAssignmentResponse> getAssignmentsByDriver(
            @PathVariable Long driverId
    ) {
        return assignmentService.getAssignmentsByDriver(driverId)
                .stream()
                .map(VehicleAssignmentResponse::from)
                .toList();
    }


    // GET DRIVER'S TRIPS
    @GetMapping("/assignments/driver/{driverId}/trips")
    public List<VehicleAssignmentResponse> getDriverTrips(
            @PathVariable Long driverId
    ) {
        return assignmentService.getAssignmentsByDriver(driverId)
                .stream()
                .map(VehicleAssignmentResponse::from)
                .toList();
    }


    // GET DRIVER'S ACTIVE VEHICLES
    @GetMapping("/assignments/driver/{driverId}/vehicles")
    public List<VehicleAssignmentResponse> getDriverVehicles(
            @PathVariable Long driverId
    ) {
        return assignmentService.getActiveAssignmentsByDriver(driverId)
                .stream()
                .map(VehicleAssignmentResponse::from)
                .toList();
    }
}
