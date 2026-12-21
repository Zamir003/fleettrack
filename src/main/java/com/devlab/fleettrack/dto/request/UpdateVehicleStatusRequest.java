package com.devlab.fleettrack.dto.request;

import com.devlab.fleettrack.entity.enums.VehicleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateVehicleStatusRequest(

        // IN_USE əl ilə qoyulmur: o, sürücü təhkim olunanda avtomatik verilir
        @Schema(example = "IN_MAINTENANCE")
        @NotNull
        VehicleStatus status
) {
}
