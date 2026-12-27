
package com.example.transportservice.scheduling.controller;

import com.example.transportservice.scheduling.dto.CreateScheduleRequest;
import com.example.transportservice.scheduling.dto.ScheduleResponse;
import com.example.transportservice.scheduling.dto.UpdateScheduleStatusRequest;
import com.example.transportservice.scheduling.service.ScheduleService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    // CREATE SCHEDULE
    @PostMapping
    public ResponseEntity<ScheduleResponse> createSchedule(
            @Valid @RequestBody CreateScheduleRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(scheduleService.createSchedule(request));
    }

    @PutMapping("/{id}")
    public ScheduleResponse update(@PathVariable UUID id,@Valid @RequestBody CreateScheduleRequest req) { return scheduleService.updateSchedule(id,req); }

    // GET ALL SCHEDULES
    @GetMapping
    public ResponseEntity<List<ScheduleResponse>> getAllSchedules() {
        return ResponseEntity.ok(
                scheduleService.getAllSchedules()
        );
    }

    // GET SCHEDULE BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ScheduleResponse> getScheduleById(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(
                scheduleService.getScheduleById(id)
        );
    }

    // GET SCHEDULES BY LINE
    @GetMapping("/line/{lineId}")
    public ResponseEntity<List<ScheduleResponse>> getSchedulesByLine(
            @PathVariable UUID lineId
    ) {
        return ResponseEntity.ok(
                scheduleService.getSchedulesByLine(lineId)
        );
    }

    // GET ACTIVE SCHEDULES
    @GetMapping("/active")
    public ResponseEntity<List<ScheduleResponse>> getActiveSchedules() {
        return ResponseEntity.ok(
                scheduleService.getActiveSchedules()
        );
    }

    // CHANGE SCHEDULE STATUS
    @PatchMapping("/{id}/status")
    public ResponseEntity<ScheduleResponse> changeScheduleStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateScheduleStatusRequest request
    ) {
        return ResponseEntity.ok(
                scheduleService.changeScheduleStatus(
                        id,
                        request.status()
                )
        );
    }
}
