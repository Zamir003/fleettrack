package com.devlab.fleettrack.dto.request;

// Create və update request-lərinin ortaq validasiya sabitləri (annotasiyalarda yalnız compile-time sabit istifadə oluna bilər)
final class VehicleValidation {

    static final String VIN_REGEX = "^(?:\\s*[A-HJ-NPR-Za-hj-npr-z0-9]){17}\\s*$";
    static final String VIN_MESSAGE = "must contain exactly 17 letters or digits (letters I, O and Q are not allowed)";

    // Boşluqlar sayılmır: "10 AB 123" → "10AB123" (2–15 simvol)
    static final String LICENSE_PLATE_REGEX = "^(?:\\s*[A-Za-z0-9-]){2,15}\\s*$";
    static final String LICENSE_PLATE_MESSAGE = "must contain 2 to 15 letters, digits or hyphens";

    static final int MIN_MODEL_YEAR = 1900;

    private VehicleValidation() {
    }
}
