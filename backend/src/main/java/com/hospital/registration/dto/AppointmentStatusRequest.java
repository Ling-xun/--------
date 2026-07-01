package com.hospital.registration.dto;

import com.hospital.registration.entity.AppointmentStatus;
import jakarta.validation.constraints.NotNull;

/**
 * 修改预约状态请求体。
 * 当前只允许通过业务方法取消或完成预约，避免随意恢复已结束状态。
 */
public record AppointmentStatusRequest(@NotNull AppointmentStatus status) {
}
