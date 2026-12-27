
package com.example.transportservice.line.service;

import com.example.transportservice.line.domain.EntityStatus;
import com.example.transportservice.line.domain.Line;
import com.example.transportservice.line.domain.LineStation;
import com.example.transportservice.line.domain.Station;
import com.example.transportservice.line.dto.LineRequest;
import com.example.transportservice.line.dto.LineResponse;
import com.example.transportservice.line.dto.LineStationRequest;
import com.example.transportservice.line.dto.LineStationResponse;
import com.example.transportservice.line.repository.LineRepository;
import com.example.transportservice.line.repository.LineStationRepository;
import com.example.transportservice.line.repository.StationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LineService {

    private final LineRepository lineRepository;
    private final LineStationRepository lineStationRepository;
    private final StationRepository stationRepository;

    public LineService(
            LineRepository lineRepository,
            LineStationRepository lineStationRepository,
            StationRepository stationRepository
    ) {
        this.lineRepository = lineRepository;
        this.lineStationRepository = lineStationRepository;
        this.stationRepository = stationRepository;
    }

    // =========================
    // LINE RETRIEVAL
    // =========================

    public List<LineResponse> getAllActiveLines() {
        return lineRepository.findByStatus(EntityStatus.ACTIVE)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<LineResponse> getAllLines(boolean includeInactive) {
        List<Line> lines = includeInactive
                ? lineRepository.findAll()
                : lineRepository.findByStatus(EntityStatus.ACTIVE);

        return lines.stream()
                .map(this::toResponse)
                .toList();
    }

    public LineResponse getLineById(UUID id) {
        return getLineById(id, false);
    }

    public LineResponse getLineById(UUID id, boolean includeInactive) {
        Line line = findLine(id);

        if (!includeInactive && line.getStatus() != EntityStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Active line not found"
            );
        }

        return toResponse(line);
    }

    public List<LineStationResponse> getLineStations(UUID lineId) {
        return getLineStations(lineId, false);
    }

    public List<LineStationResponse> getLineStations(
            UUID lineId,
            boolean includeInactive
    ) {
        Line line = findLine(lineId);

        if (!includeInactive && line.getStatus() != EntityStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Active line not found"
            );
        }

        return lineStationRepository
                .findByLine_IdOrderBySequenceOrderAsc(lineId)
                .stream()
                .filter(ls -> includeInactive
                        || ls.getStation().getStatus() == EntityStatus.ACTIVE)
                .map(this::toStationResponse)
                .toList();
    }

    // =========================
    // LINE CREATION
    // =========================

    @Transactional
    public LineResponse createLine(LineRequest request) {
        String code = normalizeCode(request.code());

        if (lineRepository.existsByCode(code)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A line with this code already exists"
            );
        }

        Line line = Line.builder()
                .code(code)
                .name(request.name())
                .description(request.description())
                .status(EntityStatus.ACTIVE)
                .build();

        return toResponse(lineRepository.save(line));
    }

    // =========================
    // LINE UPDATE
    // =========================

    @Transactional
    public LineResponse updateLine(UUID id, LineRequest request) {
        Line line = findLine(id);

        String code = normalizeCode(request.code());

        lineRepository.findByCode(code)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "A line with this code already exists"
                    );
                });

        line.changeCode(code);
        line.updateDetails(request.name(), request.description());

        return toResponse(lineRepository.save(line));
    }

    // =========================
    // LINE STATUS
    // =========================

    @Transactional
    public LineResponse changeLineStatus(
            UUID id,
            EntityStatus status
    ) {
        Line line = findLine(id);
        line.changeStatus(status);

        return toResponse(lineRepository.save(line));
    }

    // =========================
    // ADD STATION TO LINE
    // =========================

    @Transactional
    public LineStationResponse addStation(
            UUID lineId,
            LineStationRequest request
    ) {
        Line line = findLine(lineId);

        if (line.getStatus() != EntityStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot modify stations of an inactive line"
            );
        }

        Station station = findActiveStation(request.stationId());

        if (lineStationRepository.existsByLine_IdAndStation_Id(
                lineId,
                station.getId()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Station already belongs to this line"
            );
        }

        boolean orderExists = line.getLineStations().stream()
                .anyMatch(ls -> ls.getSequenceOrder()
                        .equals(request.sequenceOrder()));

        if (orderExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Sequence order already exists"
            );
        }

        line.addStation(station, request.sequenceOrder());
        lineRepository.save(line);

        return new LineStationResponse(
                station.getId(),
                station.getCode(),
                station.getName(),
                request.sequenceOrder()
        );
    }

    // =========================
    // REORDER / REPLACE STATIONS
    // =========================

    @Transactional
    public List<LineStationResponse> replaceLineStations(
            UUID lineId,
            List<LineStationRequest> requests
    ) {
        Line line = findLine(lineId);

        if (line.getStatus() != EntityStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot modify stations of an inactive line"
            );
        }

        Set<UUID> stationIds = new HashSet<>();
        Set<Integer> sequenceOrders = new HashSet<>();

        for (LineStationRequest request : requests) {
            if (!stationIds.add(request.stationId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate station in request"
                );
            }

            if (!sequenceOrders.add(request.sequenceOrder())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate sequence order in request"
                );
            }
        }

        List<Station> stations = requests.stream()
                .map(request -> findActiveStation(request.stationId()))
                .toList();

        // Remove existing associations and flush before re-inserting.
        // This avoids collisions with the unique (line_id, sequence_order)
        // database constraint during reordering.
        for (LineStation lineStation :
                List.copyOf(line.getLineStations())) {
            line.removeStation(lineStation.getStation().getId());
        }

        lineRepository.saveAndFlush(line);

        for (int i = 0; i < requests.size(); i++) {
            line.addStation(
                    stations.get(i),
                    requests.get(i).sequenceOrder()
            );
        }

        lineRepository.saveAndFlush(line);

        return lineStationRepository
                .findByLine_IdOrderBySequenceOrderAsc(lineId)
                .stream()
                .map(this::toStationResponse)
                .toList();
    }

    // =========================
    // REMOVE STATION FROM LINE
    // =========================

    @Transactional
    public void removeStation(UUID lineId, UUID stationId) {
        Line line = findLine(lineId);

        if (line.getStatus() != EntityStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot modify stations of an inactive line"
            );
        }

        boolean exists = lineStationRepository
                .existsByLine_IdAndStation_Id(lineId, stationId);

        if (!exists) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Station is not assigned to this line"
            );
        }

        line.removeStation(stationId);
        lineRepository.save(line);
    }

    // =========================
    // HELPERS
    // =========================

    private Line findLine(UUID id) {
        return lineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Line not found"
                ));
    }

    private Station findActiveStation(UUID id) {
        return stationRepository.findById(id)
                .filter(station ->
                        station.getStatus() == EntityStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active station not found: " + id
                ));
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase();
    }

    private LineResponse toResponse(Line line) {
        return new LineResponse(
                line.getId(),
                line.getCode(),
                line.getName(),
                line.getDescription(),
                line.getStatus(),
                line.getCreatedAt(),
                line.getUpdatedAt()
        );
    }

    private LineStationResponse toStationResponse(
            LineStation lineStation
    ) {
        Station station = lineStation.getStation();

        return new LineStationResponse(
                station.getId(),
                station.getCode(),
                station.getName(),
                lineStation.getSequenceOrder()
        );
    }
}
