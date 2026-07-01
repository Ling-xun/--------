package com.hospital.registration.dto;

import com.hospital.registration.entity.Period;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 排班新增/编辑请求体。
 * totalSlots 表示该医生在指定日期和时段可预约的总号源数。
 */
public record ScheduleRequest(
        @NotNull Long doctorId,
        @NotNull LocalDate workDate,
        @NotNull Period period,
        @NotNull @Min(1) Integer totalSlots,
        Boolean enabled
) {
}
