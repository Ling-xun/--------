package com.hospital.registration.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 后台现场挂号请求体。
 * 后台只需要选择已存在患者和排班，再填写可选备注即可创建预约。
 */
public record AppointmentCreateRequest(
        @NotNull Long patientId,
        @NotNull Long scheduleId,
        @Size(max = 300) String note
) {
}
