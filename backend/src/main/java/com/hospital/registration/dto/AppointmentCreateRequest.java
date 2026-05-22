package com.hospital.registration.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AppointmentCreateRequest(
        @NotNull Long patientId,
        @NotNull Long scheduleId,
        @Size(max = 300) String note
) {
}
