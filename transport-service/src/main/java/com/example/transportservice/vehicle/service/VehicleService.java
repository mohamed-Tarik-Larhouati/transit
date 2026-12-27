
package com.example.transportservice.vehicle.service;

import com.example.transportservice.vehicle.domain.Vehicle;
import com.example.transportservice.vehicle.domain.VehicleStatus;
import com.example.transportservice.vehicle.dto.CreateVehicleRequest;
import com.example.transportservice.vehicle.dto.UpdateVehicleRequest;
import com.example.transportservice.vehicle.dto.VehicleResponse;
import com.example.transportservice.vehicle.repository.VehicleRepository;
import com.example.transportservice.common.exception.VehicleNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final com.example.transportservice.vehicle.assignment.repository.VehicleAssignmentRepository assignments;

    public VehicleResponse createVehicle(CreateVehicleRequest request) {

        String registrationNumber = request.registrationNumber()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (vehicleRepository.existsByRegistrationNumber(registrationNumber)) {
            throw new IllegalArgumentException(
                    "A vehicle with this registration number already exists"
            );
        }

        Vehicle vehicle = Vehicle.builder()
                .registrationNumber(registrationNumber)
                .brand(request.brand())
                .model(request.model())
                .capacity(request.capacity())
                .type(request.type())
                .status(VehicleStatus.AVAILABLE)
                .build();

        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(UUID id) {
        return VehicleResponse.from(findVehicle(id));
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> getAllVehicles() {
        return vehicleRepository.findAll()
                .stream()
                .map(VehicleResponse::from)
                .toList();
    }

    public VehicleResponse updateVehicle(
            UUID id,
            UpdateVehicleRequest request
    ) {
        Vehicle vehicle = vehicleRepository.lockById(id).orElseThrow(() -> new VehicleNotFoundException("Vehicle not found"));
        if(!assignments.findByVehicle_IdAndStatus(id,com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus.ACTIVE).isEmpty())
            throw new IllegalArgumentException("Release active assignments before modifying vehicle");

        vehicle.updateDetails(
                request.brand(),
                request.model(),
                request.capacity(),
                request.type()
        );

        return VehicleResponse.from(vehicle);
    }

    public VehicleResponse changeVehicleStatus(
            UUID id,
            VehicleStatus status
    ) {
        Vehicle vehicle = vehicleRepository.lockById(id).orElseThrow(() -> new VehicleNotFoundException("Vehicle not found"));
        if(!assignments.findByVehicle_IdAndStatus(id,com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus.ACTIVE).isEmpty())
            throw new IllegalArgumentException("Release active assignments before modifying vehicle");
        vehicle.changeStatus(status);

        return VehicleResponse.from(vehicle);
    }

    public void deleteVehicle(UUID id) {
        Vehicle vehicle = vehicleRepository.lockById(id).orElseThrow(() -> new VehicleNotFoundException("Vehicle not found"));
        if(!assignments.findByVehicle_IdAndStatus(id,com.example.transportservice.vehicle.assignment.domain.VehicleAssignmentStatus.ACTIVE).isEmpty())
            throw new IllegalArgumentException("Release active assignments before modifying vehicle");
        vehicleRepository.delete(vehicle);
    }

    private Vehicle findVehicle(UUID id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new VehicleNotFoundException(
                        "Vehicle not found with ID: " + id
                ));
    }
}
