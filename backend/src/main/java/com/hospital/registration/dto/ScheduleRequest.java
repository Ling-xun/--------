package com.hospital.registration.dto;

import com.hospital.registration.entity.Period;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ScheduleRequest(
        @NotNull Long doctorId,
        @NotNull LocalDate workDate,
        @NotNull Period period,
        @NotNull @Min(1) Integer totalSlots,
        Boolean enabled
) {
}
