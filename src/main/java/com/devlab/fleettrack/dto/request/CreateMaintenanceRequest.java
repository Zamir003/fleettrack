package com.devlab.fleettrack.dto.request;

import com.devlab.fleettrack.entity.enums.MaintenanceStatus;
import com.devlab.fleettrack.entity.enums.MaintenanceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateMaintenanceRequest(

        @Schema(example = "OIL_CHANGE")
        @NotNull
        MaintenanceType type,

        @Schema(example = "Engine oil and filter replacement")
        @Size(max = 500)
        String description,

        @Schema(example = "2026-12-28", description = "Planned date for SCHEDULED, actual date for COMPLETED")
        @NotNull
        LocalDate serviceDate,

        @Schema(example = "52000", description = "Mileage in kilometers; required for COMPLETED")
        @PositiveOrZero
        Integer mileageAtService,

        @Schema(example = "120.50")
        @PositiveOrZero
        @Digits(integer = 8, fraction = 2)
        BigDecimal cost,

        @Schema(example = "2027-06-28")
        LocalDate nextDueDate,

        @Schema(example = "62000", description = "Mileage in kilometers")
        @PositiveOrZero
        Integer nextDueMileage,

        @Schema(example = "SCHEDULED", description = "SCHEDULED (default) or COMPLETED to record a past service")
        MaintenanceStatus status
) {
}
