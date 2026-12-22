package com.devlab.fleettrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompleteMaintenanceRequest(

        @Schema(example = "2026-12-28", description = "Actual service date (cannot be in the future)")
        @NotNull
        LocalDate serviceDate,

        @Schema(example = "52350", description = "Actual mileage in kilometers")
        @NotNull
        @PositiveOrZero
        Integer mileageAtService,

        @Schema(example = "135.00")
        @PositiveOrZero
        @Digits(integer = 8, fraction = 2)
        BigDecimal cost
) {
}
