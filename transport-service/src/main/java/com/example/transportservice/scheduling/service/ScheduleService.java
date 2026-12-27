package com.example.transportservice.scheduling.service;

import com.example.transportservice.line.domain.Line;
import com.example.transportservice.line.repository.LineRepository;

import com.example.transportservice.scheduling.domain.Schedule;
import com.example.transportservice.scheduling.domain.ScheduleStatus;
import com.example.transportservice.scheduling.dto.CreateScheduleRequest;
import com.example.transportservice.scheduling.dto.ScheduleResponse;
import com.example.transportservice.scheduling.repository.ScheduleRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final LineRepository lineRepository;
    private final com.example.transportservice.scheduling.repository.TripRepository tripRepository;

    public ScheduleResponse createSchedule(CreateScheduleRequest request) {

        Line line = lineRepository.findById(request.lineId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Line not found: " + request.lineId()
                ));

        if(line.getStatus()!=com.example.transportservice.line.domain.EntityStatus.ACTIVE) throw new IllegalArgumentException("Line is inactive");
        Schedule schedule = Schedule.builder()
                .line(line)
                .name(request.name())
                .validFrom(request.validFrom())
                .validUntil(request.validUntil())
                .firstDepartureTime(request.firstDepartureTime())
                .lastDepartureTime(request.lastDepartureTime())
                .frequencyMinutes(request.frequencyMinutes())
                .operatingDays(request.operatingDays())
                .status(ScheduleStatus.ACTIVE)
                .build();

        return ScheduleResponse.from(scheduleRepository.save(schedule));
    }

    public ScheduleResponse updateSchedule(UUID id, CreateScheduleRequest request) {
        Schedule schedule=findSchedule(id);
        if (tripRepository.existsBySchedule_Id(id)) throw new IllegalArgumentException("Schedule has generated trips; create a new schedule instead");
        Line line=lineRepository.findById(request.lineId()).orElseThrow(() -> new IllegalArgumentException("Line not found"));
        if (line.getStatus() != com.example.transportservice.line.domain.EntityStatus.ACTIVE) throw new IllegalArgumentException("Line is inactive");
        schedule.updateDetails(line,request.name(),request.validFrom(),request.validUntil(),request.firstDepartureTime(),request.lastDepartureTime(),request.frequencyMinutes(),request.operatingDays());
        return ScheduleResponse.from(scheduleRepository.saveAndFlush(schedule));
    }
    @Transactional(readOnly = true)
    public ScheduleResponse getScheduleById(UUID id) {

        Schedule schedule = findSchedule(id);

        return ScheduleResponse.from(schedule);
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> getAllSchedules() {

        return scheduleRepository.findAll()
                .stream()
                .map(ScheduleResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> getSchedulesByLine(UUID lineId) {

        if (!lineRepository.existsById(lineId)) {
            throw new IllegalArgumentException(
                    "Line not found: " + lineId
            );
        }

        return scheduleRepository.findByLineId(lineId)
                .stream()
                .map(ScheduleResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> getActiveSchedules() {

        return scheduleRepository.findByStatus(ScheduleStatus.ACTIVE)
                .stream()
                .map(ScheduleResponse::from)
                .toList();
    }

    public ScheduleResponse changeScheduleStatus(
            UUID id,
            ScheduleStatus status
    ) {
        Schedule schedule = findSchedule(id);

        schedule.changeStatus(status);

        return ScheduleResponse.from(schedule);
    }

    private Schedule findSchedule(UUID id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Schedule not found: " + id
                ));
    }
}