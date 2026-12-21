package com.devlab.fleettrack.dto.response;

import com.devlab.fleettrack.entity.enums.VehicleStatus;

import java.time.Instant;

public record VehicleResponse(
        Long id,
        String vin,
        String licensePlate,
        String make,
        String model,
        Integer modelYear,
        Integer mileage,
        VehicleStatus status,
        // Sürücü təhkim olunmayıbsa null
        DriverSummaryResponse assignedDriver,
        Instant lastSeenAt,
        Instant createdAt,
        Instant updatedAt
) {
}
