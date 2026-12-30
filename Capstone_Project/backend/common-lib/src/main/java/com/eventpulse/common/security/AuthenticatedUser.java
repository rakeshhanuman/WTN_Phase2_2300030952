package com.eventpulse.common.security;

public record AuthenticatedUser(
        Long userId,
        String email,
        String fullName,
        String role
) {
    public boolean hasAnyRole(String... allowedRoles) {
        if (role == null) return false;
        String normalized = role.startsWith("ROLE_") ? role.substring(5) : role;
        for (String allowed : allowedRoles) {
            if (normalized.equalsIgnoreCase(allowed)) {
                return true;
            }
        }
        return false;
    }
}
