
package com.example.transportservice.line.service;

import com.example.transportservice.line.domain.EntityStatus;
import com.example.transportservice.line.domain.Station;
import com.example.transportservice.line.dto.StationRequest;
import com.example.transportservice.line.dto.StationResponse;
import com.example.transportservice.line.repository.StationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class StationService {

    private final StationRepository stationRepository;

    public StationService(StationRepository stationRepository) {
        this.stationRepository = stationRepository;
    }

    @Transactional(readOnly = true)
    public List<StationResponse> getAllStations() { return stationRepository.findAll().stream().map(this::toResponse).toList(); }

    @Transactional(readOnly = true)
    public List<StationResponse> getAllActiveStations() {
        return stationRepository.findByStatus(EntityStatus.ACTIVE)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StationResponse getStationById(UUID id) {
        Station station = stationRepository.findById(id)
                .filter(s -> s.getStatus() == EntityStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active station not found"
                ));

        return toResponse(station);
    }

    public StationResponse createStation(StationRequest request) {
        validateRequest(request);

        String code = normalizeCode(request.code());

        if (stationRepository.existsByCode(code)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A station with this code already exists"
            );
        }

        Station station = Station.builder()
                .code(code)
                .name(request.name().trim())
                .address(request.address())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .status(request.status())
                .build();

        return toResponse(stationRepository.save(station));
    }

    public StationResponse updateStation(UUID id, StationRequest request) {
        validateRequest(request);

        Station station = stationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Station not found"
                ));

        String code = normalizeCode(request.code());

        stationRepository.findByCode(code)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Another station already uses this code"
                    );
                });

        station.changeCode(code);

        station.updateDetails(
                request.name(),
                request.address(),
                request.latitude(),
                request.longitude()
        );

        if (request.status() != null) {
            station.changeStatus(request.status());
        }

        return toResponse(stationRepository.save(station));
    }

    public void deactivateStation(UUID id) {
        Station station = stationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Station not found"
                ));

        station.changeStatus(EntityStatus.INACTIVE);
        stationRepository.save(station);
    }

    private void validateRequest(StationRequest request) {
        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Station request is required"
            );
        }

        if (request.code() == null || request.code().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Station code is required"
            );
        }

        if (request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Station name is required"
            );
        }

        BigDecimal latitude = request.latitude();
        BigDecimal longitude = request.longitude();

        if (latitude != null &&
                (latitude.compareTo(BigDecimal.valueOf(-90)) < 0 ||
                        latitude.compareTo(BigDecimal.valueOf(90)) > 0)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Latitude must be between -90 and 90"
            );
        }

        if (longitude != null &&
                (longitude.compareTo(BigDecimal.valueOf(-180)) < 0 ||
                        longitude.compareTo(BigDecimal.valueOf(180)) > 0)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Longitude must be between -180 and 180"
            );
        }
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase();
    }

    private StationResponse toResponse(Station station) {
        return new StationResponse(
                station.getId(),
                station.getCode(),
                station.getName(),
                station.getAddress(),
                station.getLatitude(),
                station.getLongitude(),
                station.getStatus(),
                station.getCreatedAt(),
                station.getUpdatedAt()
        );
    }
}
