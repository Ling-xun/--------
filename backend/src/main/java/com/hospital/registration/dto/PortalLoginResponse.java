package com.hospital.registration.dto;

public record PortalLoginResponse(
        String token,
        String role,
        Long id,
        String displayName,
        String phone
) {
}
