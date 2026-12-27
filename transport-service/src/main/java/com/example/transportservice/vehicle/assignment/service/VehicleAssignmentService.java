
package com.example.transportservice.vehicle.assignment.service;

import com.example.transportservice.common.exception.ResourceNotFoundException;

import com.example.transportservice.scheduling.domain.Trip;
import com.example.transportservice.scheduling.domain.TripStatus;
import com.example.transportservice.scheduling.domain.TripStop;
import com.example.transportservice.scheduling.repository.TripRepository;

import com.example.transportservice.vehicle.assignment.domain.VehicleAssignment;
import com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus;
import com.example.transportservice.vehicle.assignment.repository.VehicleAssignmentRepository;

import com.example.transportservice.vehicle.domain.Vehicle;
import com.example.transportservice.vehicle.domain.VehicleStatus;
import com.example.transportservice.vehicle.repository.VehicleRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleAssignmentService {

    private final VehicleAssignmentRepository assignmentRepository;
    private final VehicleRepository vehicleRepository;
    private final TripRepository tripRepository;
    private final DriverClient driverClient;
    private final com.example.transportservice.booking.BookingRepository bookings;


    // ASSIGN A VEHICLE AND DRIVER TO A TRIP
    public VehicleAssignment assignVehicle(
            UUID tripId,
            UUID vehicleId,
            Long driverId
    ) {

        // Validate driver ID when provided.
        if (driverId != null && driverId <= 0) {
            throw new IllegalArgumentException(
                    "Driver ID must be a positive number"
            );
        }

        driverClient.requireActive(driverId);
        // Find trip.
        Trip trip = tripRepository.lockById(tripId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Trip not found"));

        // Find vehicle.
        Vehicle vehicle = vehicleRepository.lockById(vehicleId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vehicle not found"));

        // Only scheduled trips can receive an assignment.
        if (trip.getStatus() != TripStatus.SCHEDULED) {
            throw new IllegalArgumentException(
                    "A vehicle can only be assigned to a scheduled trip"
            );
        }

        // Vehicle must be available.
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new IllegalArgumentException(
                    "Vehicle is not available"
            );
        }

        // Prevent multiple active assignments for one trip.
        boolean tripAlreadyAssigned =
                assignmentRepository.existsByTrip_IdAndStatus(
                        tripId,
                        VehicleAssignmentStatus.ACTIVE
                );

        if (tripAlreadyAssigned) {
            throw new IllegalArgumentException(
                    "This trip already has an active vehicle assignment"
            );
        }

        // Calculate the trip's scheduled time interval.
        LocalDateTime start = LocalDateTime.of(
                trip.getTripDate(),
                trip.getDepartureTime()
        );

        List<TripStop> orderedStops = trip.getStops().stream()
                .sorted(Comparator.comparing(TripStop::getStopOrder))
                .toList();

        if (orderedStops.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two stops are required before assigning a vehicle"
            );
        }

        TripStop finalStop = orderedStops.get(orderedStops.size() - 1);

        if (finalStop.getArrivalTime() == null) {
            throw new IllegalArgumentException(
                    "The final stop must have an arrival time"
            );
        }

        LocalDateTime end = LocalDateTime.of(
                trip.getTripDate(),
                finalStop.getArrivalTime()
        );

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException(
                    "Invalid trip duration. Overnight trips are not supported yet"
            );
        }

        // Prevent overlapping assignments for this vehicle.
        boolean vehicleOverlapping =
                assignmentRepository
                        .existsByVehicle_IdAndStatusAndScheduledStartAtLessThanAndScheduledEndAtGreaterThan(
                                vehicleId,
                                VehicleAssignmentStatus.ACTIVE,
                                end,
                                start
                        );

        if (vehicleOverlapping) {
            throw new IllegalArgumentException(
                    "Vehicle already has an assignment during this period"
            );
        }

        // Prevent overlapping assignments for the same driver.
        if (driverId != null) {

            boolean driverOverlapping =
                    assignmentRepository
                            .existsByDriverIdAndStatusAndScheduledStartAtLessThanAndScheduledEndAtGreaterThan(
                                    driverId,
                                    VehicleAssignmentStatus.ACTIVE,
                                    end,
                                    start
                            );

            if (driverOverlapping) {
                throw new IllegalArgumentException(
                        "Driver already has an assignment during this period"
                );
            }
        }

        if (orderedStops.size() != trip.getSchedule().getLine().getLineStations().size())
            throw new IllegalArgumentException("Complete the trip stops before assignment");
        // Create assignment.
        VehicleAssignment assignment = VehicleAssignment.create(
                vehicle,
                trip,
                driverId,
                start,
                end
        );

        return assignmentRepository.save(assignment);
    }


    // RELEASE AN ASSIGNMENT
    public VehicleAssignment releaseAssignment(UUID assignmentId) {

        VehicleAssignment assignment =
                assignmentRepository.findById(assignmentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Vehicle assignment not found"
                                )
                        );

        tripRepository.lockById(assignment.getTrip().getId()).orElseThrow();
        if (bookings.existsByTripIdAndStatus(assignment.getTrip().getId(),"CONFIRMED"))
            throw new IllegalArgumentException("Cannot release a trip with confirmed bookings");
        assignment.release();

        return assignmentRepository.save(assignment);
    }


    // GET ASSIGNMENT BY ID
    @Transactional(readOnly = true)
    public VehicleAssignment getAssignmentById(UUID assignmentId) {

        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Vehicle assignment not found"
                        )
                );
    }


    // GET ALL ASSIGNMENTS
    @Transactional(readOnly = true)
    public List<VehicleAssignment> getAllAssignments() {

        return assignmentRepository.findAll();
    }


    // GET ASSIGNMENTS FOR A VEHICLE
    @Transactional(readOnly = true)
    public List<VehicleAssignment> getAssignmentsByVehicle(UUID vehicleId) {

        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found");
        }

        return assignmentRepository.findByVehicle_IdAndStatus(
                vehicleId,
                VehicleAssignmentStatus.ACTIVE
        );
    }


    // GET ASSIGNMENTS FOR A TRIP
    @Transactional(readOnly = true)
    public List<VehicleAssignment> getAssignmentsByTrip(UUID tripId) {

        if (!tripRepository.existsById(tripId)) {
            throw new ResourceNotFoundException("Trip not found");
        }

        return assignmentRepository.findByTrip_Id(tripId);
    }


    // GET ALL ASSIGNMENTS FOR A DRIVER
    @Transactional(readOnly = true)
    public List<VehicleAssignment> getAssignmentsByDriver(Long driverId) {

        if (driverId == null || driverId <= 0) {
            throw new IllegalArgumentException("Invalid driver ID");
        }

        return assignmentRepository.findByDriverId(driverId);
    }


    // GET ACTIVE ASSIGNMENTS FOR A DRIVER
    @Transactional(readOnly = true)
    public List<VehicleAssignment> getActiveAssignmentsByDriver(
            Long driverId
    ) {

        if (driverId == null || driverId <= 0) {
            throw new IllegalArgumentException("Invalid driver ID");
        }

        return assignmentRepository.findByDriverIdAndStatus(
                driverId,
                VehicleAssignmentStatus.ACTIVE
        );
    }
}
