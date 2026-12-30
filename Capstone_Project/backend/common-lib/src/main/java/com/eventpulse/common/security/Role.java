package com.eventpulse.common.security;

public enum Role {
    STUDENT,
    ORGANIZER,
    STAFF,
    ADMIN;

    public String asAuthority() {
        return "ROLE_" + name();
    }
}
