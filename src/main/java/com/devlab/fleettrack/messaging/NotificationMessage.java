package com.devlab.fleettrack.messaging;

import com.devlab.fleettrack.entity.enums.NotificationType;

import java.time.Instant;

public record NotificationMessage(
        NotificationType type,
        String message,
        Long vehicleId,
        Instant createdAt
) {
}
