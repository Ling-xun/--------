package com.hospital.registration.security;

import java.time.LocalDateTime;

public record PortalSession(
        Long userId,
        String role,
        String displayName,
        String phone,
        LocalDateTime expiresAt
) {
}
