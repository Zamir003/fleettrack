package com.devlab.fleettrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponse(

        String accessToken,

        @Schema(example = "Bearer")
        String tokenType,

        @Schema(example = "3600")
        long expiresIn
) {

    public static LoginResponse bearer(String accessToken, long expiresIn) {
        return new LoginResponse(accessToken, "Bearer", expiresIn);
    }
}
