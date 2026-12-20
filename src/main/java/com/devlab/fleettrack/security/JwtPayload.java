package com.devlab.fleettrack.security;

import com.devlab.fleettrack.entity.enums.Role;

import java.time.Instant;

public record JwtPayload(String email, Role role, Instant expiresAt) {
}
