package com.devlab.fleettrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @Schema(example = "admin@fleettrack.local")
        @NotBlank
        @Email
        String email,

        @Schema(example = "Admin12345")
        @NotBlank
        String password
) {
}
