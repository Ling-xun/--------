package com.hospital.registration.dto;

public record CurrentAdminResponse(
        String username,
        String displayName,
        String role
) {
}
