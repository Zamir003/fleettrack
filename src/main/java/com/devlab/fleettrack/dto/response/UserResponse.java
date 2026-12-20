package com.devlab.fleettrack.dto.response;

import com.devlab.fleettrack.entity.enums.Role;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        Role role,
        boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {
}
