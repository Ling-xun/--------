package com.hospital.registration.dto;

public record AdminLoginResponse(
        String token,
        String username,
        String displayName,
        String role
) {
}
