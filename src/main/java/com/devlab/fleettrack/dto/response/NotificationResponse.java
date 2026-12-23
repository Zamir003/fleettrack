package com.devlab.fleettrack.dto.response;

import com.devlab.fleettrack.entity.Notification;
import com.devlab.fleettrack.entity.enums.NotificationType;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        NotificationType type,
        String message,
        Long vehicleId,
        Instant createdAt
) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getMessage(),
                notification.getVehicle().getId(),
                notification.getCreatedAt()
        );
    }
}
