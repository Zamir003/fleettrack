package com.devlab.fleettrack.dto.response;

import com.devlab.fleettrack.entity.VehicleLocation;

import java.time.Instant;

public record VehicleLocationResponse(
        Long vehicleId,
        double latitude,
        double longitude,
        Instant recordedAt
) {

    public static VehicleLocationResponse from(VehicleLocation location) {
        return new VehicleLocationResponse(
                location.getVehicle().getId(),
                location.getLatitude(),
                location.getLongitude(),
                location.getRecordedAt()
        );
    }
}
