package com.devlab.fleettrack.dto.response;

import com.devlab.fleettrack.entity.enums.MaintenanceStatus;
import com.devlab.fleettrack.entity.enums.MaintenanceType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record MaintenanceResponse(
        Long id,
        Long vehicleId,
        MaintenanceType type,
        String description,
        LocalDate serviceDate,
        Integer mileageAtService,
        BigDecimal cost,
        LocalDate nextDueDate,
        Integer nextDueMileage,
        MaintenanceStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
