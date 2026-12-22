package com.devlab.fleettrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;

import java.time.Instant;

// GET /api/v1/vehicles/{vehicleId}/locations üçün query parametrləri; hər ikisi könüllüdür
public record LocationFilter(

        @Schema(description = "Recorded at or after this time, ISO format", example = "2026-12-23T00:00:00Z")
        Instant from,

        @Schema(description = "Recorded at or before this time, ISO format", example = "2026-12-31T00:00:00Z")
        Instant to
) {

    @Schema(hidden = true)
    @AssertTrue(message = "from must be less than or equal to to")
    public boolean isRangeValid() {
        return from == null || to == null || !from.isAfter(to);
    }
}
