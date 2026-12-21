package com.devlab.fleettrack.dto.request;

import com.devlab.fleettrack.entity.enums.DriverStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateDriverStatusRequest(

        @Schema(example = "ON_LEAVE")
        @NotNull
        DriverStatus status
) {
}
