package com.devlab.fleettrack.dto.request;

import com.devlab.fleettrack.entity.enums.DriverStatus;
import com.devlab.fleettrack.entity.enums.LicenseCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// GET /api/v1/drivers üçün query parametrləri; hamısı könüllüdür, boş gələn nəzərə alınmır
public record DriverFilter(

        @Schema(description = "Driver status", example = "ACTIVE")
        DriverStatus status,

        @Schema(description = "License category", example = "B")
        LicenseCategory licenseCategory,

        @Schema(description = "Case-insensitive search in first name, last name, full name, email and license number",
                example = "mammadov")
        @Size(max = 100)
        String search,

        @Schema(description = "Drivers whose license expires before this date (exclusive)", example = "2027-01-01")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate licenseExpiresBefore
) {
}
