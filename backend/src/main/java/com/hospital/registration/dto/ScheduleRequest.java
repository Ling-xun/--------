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
        // 排班所属医生。
        @NotNull Long doctorId,
        // 出诊日期，服务层禁止创建过去日期。
        @NotNull LocalDate workDate,
        // 上午、下午或晚上。
        @NotNull Period period,
        // 该排班可预约的总号源数。
        @NotNull @Min(1) Integer totalSlots,
        // 是否对患者端开放预约。
        Boolean enabled
) {
}
