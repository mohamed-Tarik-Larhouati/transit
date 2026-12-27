
package com.example.transportservice.scheduling.dto;

import com.example.transportservice.scheduling.domain.Schedule;
import com.example.transportservice.scheduling.domain.ScheduleStatus;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

public record ScheduleResponse(
        UUID id,
        UUID lineId,
        String name,
        LocalDate validFrom,
        LocalDate validUntil,
        LocalTime firstDepartureTime,
        LocalTime lastDepartureTime,
        Integer frequencyMinutes,
        Set<DayOfWeek> operatingDays,
        ScheduleStatus status
) {
    public static ScheduleResponse from(Schedule schedule) {
        return new ScheduleResponse(
                schedule.getId(),
                schedule.getLine().getId(),
                schedule.getName(),
                schedule.getValidFrom(),
                schedule.getValidUntil(),
                schedule.getFirstDepartureTime(),
                schedule.getLastDepartureTime(),
                schedule.getFrequencyMinutes(),
                schedule.getOperatingDays(),
                schedule.getStatus()
        );
    }
}
