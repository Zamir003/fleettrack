package com.devlab.fleettrack.dto.response;

import com.devlab.fleettrack.entity.enums.DriverStatus;
import com.devlab.fleettrack.entity.enums.LicenseCategory;

import java.time.Instant;
import java.time.LocalDate;

public record DriverResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        String address,
        String licenseNumber,
        LicenseCategory licenseCategory,
        LocalDate licenseExpiryDate,
        DriverStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
