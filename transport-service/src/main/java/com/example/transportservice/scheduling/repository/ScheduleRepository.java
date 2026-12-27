
package com.example.transportservice.scheduling.repository;

import com.example.transportservice.scheduling.domain.Schedule;
import com.example.transportservice.scheduling.domain.ScheduleStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ScheduleRepository extends JpaRepository<Schedule, UUID> {

    List<Schedule> findByStatus(ScheduleStatus status);

    List<Schedule> findByLineId(UUID lineId);

    List<Schedule> findByLineIdAndStatus(
            UUID lineId,
            ScheduleStatus status
    );
}
