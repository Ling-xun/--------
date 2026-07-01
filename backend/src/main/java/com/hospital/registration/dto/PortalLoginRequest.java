package com.hospital.registration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PortalLoginRequest(
        @NotBlank @Size(max = 30) String phone,
        @NotBlank @Size(max = 80) String password
) {
}
