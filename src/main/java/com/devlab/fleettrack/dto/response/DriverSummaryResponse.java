package com.devlab.fleettrack.dto.response;

// Maşın cavabının içində sürücünün qısa məlumatı (tam DriverResponse lazım deyil)
public record DriverSummaryResponse(
        Long id,
        String firstName,
        String lastName
) {
}
