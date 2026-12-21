package com.devlab.fleettrack.dto.request;

import com.devlab.fleettrack.entity.enums.VehicleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// GET /api/v1/vehicles üçün query parametrləri; hamısı könüllüdür, boş gələn nəzərə alınmır
public record VehicleFilter(

        @Schema(description = "Vehicle status", example = "AVAILABLE")
        VehicleStatus status,

        @Schema(description = "Case-insensitive partial match on make", example = "toyota")
        @Size(max = 50)
        String make,

        @Schema(description = "Case-insensitive partial match on model", example = "camry")
        @Size(max = 50)
        String model,

        @Schema(description = "Minimum model year (inclusive)", example = "2018")
        @Min(VehicleValidation.MIN_MODEL_YEAR)
        @Max(9999)
        Integer modelYearFrom,

        @Schema(description = "Maximum model year (inclusive)", example = "2024")
        @Min(VehicleValidation.MIN_MODEL_YEAR)
        @Max(9999)
        Integer modelYearTo,

        @Schema(description = "Vehicles assigned to this driver", example = "1")
        @Positive
        Long assignedDriverId,

        @Schema(description = "true: only vehicles without a driver, false: only vehicles with a driver")
        Boolean unassigned,

        @Schema(description = "Case-insensitive partial match on VIN or license plate (spaces are ignored)",
                example = "10AB")
        @Size(max = 30)
        String search
) {

    // Hibernate Validator "is..." metodunu getter kimi yoxlayır; xəta "modelYearRangeValid" sahəsi ilə qayıdır
    @Schema(hidden = true)
    @AssertTrue(message = "modelYearFrom must be less than or equal to modelYearTo")
    public boolean isModelYearRangeValid() {
        return modelYearFrom == null || modelYearTo == null || modelYearFrom <= modelYearTo;
    }
}
