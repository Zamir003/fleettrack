package com.devlab.fleettrack.entity.enums;

// Axın: SCHEDULED → IN_PROGRESS → COMPLETED; SCHEDULED / OVERDUE → CANCELLED
public enum MaintenanceStatus {

    SCHEDULED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    OVERDUE
}
