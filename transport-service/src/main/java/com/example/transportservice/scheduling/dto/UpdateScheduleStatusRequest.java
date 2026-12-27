
package com.example.transportservice.scheduling.dto;

import com.example.transportservice.scheduling.domain.ScheduleStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateScheduleStatusRequest(

        @NotNull(message = "Schedule status is required")
        ScheduleStatus status

) {
}
