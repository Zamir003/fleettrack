package com.devlab.fleettrack.dto.request;

import com.devlab.fleettrack.entity.enums.MaintenanceStatus;
import com.devlab.fleettrack.entity.enums.MaintenanceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// GET /api/v1/vehicles/{vehicleId}/maintenance-records üçün query parametrləri; hamısı könüllüdür
public record MaintenanceFilter(

        @Schema(description = "Maintenance type", example = "OIL_CHANGE")
        MaintenanceType type,

        @Schema(description = "Maintenance status", example = "COMPLETED")
        MaintenanceStatus status,

        // Query parametrində tarix ISO formatında gəlir: 2026-01-31
        @Schema(description = "Service date from (inclusive), ISO format", example = "2026-01-01")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate serviceDateFrom,

        @Schema(description = "Service date to (inclusive), ISO format", example = "2026-12-31")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate serviceDateTo
) {

    // Xəta "serviceDateRangeValid" sahəsi ilə 400 kimi qayıdır
    @Schema(hidden = true)
    @AssertTrue(message = "serviceDateFrom must be less than or equal to serviceDateTo")
    public boolean isServiceDateRangeValid() {
        return serviceDateFrom == null || serviceDateTo == null || !serviceDateFrom.isAfter(serviceDateTo);
    }
}
