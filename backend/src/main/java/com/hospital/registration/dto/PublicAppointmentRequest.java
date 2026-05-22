package com.hospital.registration.dto;

import com.hospital.registration.entity.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PublicAppointmentRequest(
        @NotBlank @Size(max = 60) String patientName,
        @NotNull Gender gender,
        @NotBlank @Size(max = 30) String phone,
        @Size(max = 30) String idCard,
        LocalDate birthday,
        @Size(max = 200) String address,
        @NotNull Long scheduleId,
        @Size(max = 300) String note
) {
}
