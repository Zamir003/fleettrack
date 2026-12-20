package com.devlab.fleettrack.dto.request;

import com.devlab.fleettrack.entity.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(

        @Schema(example = "manager@fleettrack.local")
        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        // BCrypt yalnız ilk 72 baytı nəzərə alır, ona görə yuxarı hədd 72-dir
        @Schema(example = "Manager12345")
        @NotBlank
        @Size(min = 8, max = 72)
        String password,

        @Schema(example = "John Smith")
        @NotBlank
        @Size(max = 100)
        String fullName,

        @Schema(example = "FLEET_MANAGER")
        @NotNull
        Role role
) {
}
