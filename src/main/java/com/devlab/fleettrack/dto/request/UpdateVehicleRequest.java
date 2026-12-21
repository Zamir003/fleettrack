package com.devlab.fleettrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// PUT: bütün sahələr göndərilir. Status ayrıca PATCH /status ilə, sürücü isə PUT/DELETE /driver ilə dəyişir
public record UpdateVehicleRequest(

        @Schema(example = "1HGCM82633A004352")
        @NotBlank
        @Pattern(regexp = VehicleValidation.VIN_REGEX, message = VehicleValidation.VIN_MESSAGE)
        String vin,

        @Schema(example = "10-AB-123")
        @NotBlank
        @Pattern(regexp = VehicleValidation.LICENSE_PLATE_REGEX, message = VehicleValidation.LICENSE_PLATE_MESSAGE)
        String licensePlate,

        @Schema(example = "Toyota")
        @NotBlank
        @Size(max = 50)
        String make,

        @Schema(example = "Camry")
        @NotBlank
        @Size(max = 50)
        String model,

        @Schema(example = "2022")
        @NotNull
        @Min(VehicleValidation.MIN_MODEL_YEAR)
        Integer modelYear,

        @Schema(example = "52000", description = "Mileage in kilometers")
        @NotNull
        @PositiveOrZero
        Integer mileage
) {
}
