package com.hospital.registration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(
        @NotBlank @Size(max = 80) String name,
        @Size(max = 80) String location,
        @Size(max = 500) String description,
        Boolean enabled
) {
}
