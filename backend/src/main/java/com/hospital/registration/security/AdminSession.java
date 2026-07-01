package com.hospital.registration.security;

import java.time.LocalDateTime;

public record AdminSession(
        Long adminId,
        String username,
        String displayName,
        String role,
        LocalDateTime expiresAt
) {
}
