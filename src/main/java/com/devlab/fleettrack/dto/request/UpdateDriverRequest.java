package com.devlab.fleettrack.dto.request;

import com.devlab.fleettrack.entity.enums.LicenseCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// PUT: bütün sahələr göndərilir. Status burada yoxdur, o ayrıca PATCH /status ilə dəyişir
public record UpdateDriverRequest(

        @Schema(example = "Ali")
        @NotBlank
        @Size(max = 50)
        String firstName,

        @Schema(example = "Mammadov")
        @NotBlank
        @Size(max = 50)
        String lastName,

        @Schema(example = "ali.mammadov@example.com")
        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @Schema(example = "+994501234567")
        @NotBlank
        @Pattern(regexp = DriverValidation.PHONE_REGEX, message = DriverValidation.PHONE_MESSAGE)
        String phone,

        @Schema(example = "1990-05-15")
        @NotNull
        @Past
        LocalDate dateOfBirth,

        @Schema(example = "Baku, Nizami str. 10")
        @Size(max = 255)
        String address,

        @Schema(example = "AB123456")
        @NotBlank
        @Size(max = 30)
        String licenseNumber,

        @Schema(example = "B")
        @NotNull
        LicenseCategory licenseCategory,

        // Mövcud sürücünün lisenziyası artıq bitmiş ola bilər, ona görə @Future yoxdur
        @Schema(example = "2030-01-01")
        @NotNull
        LocalDate licenseExpiryDate
) {
}
