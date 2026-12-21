package com.devlab.fleettrack.dto.request;

// Create və update request-lərinin ortaq validasiya sabitləri (annotasiyalarda yalnız compile-time sabit istifadə oluna bilər)
final class DriverValidation {

    static final String PHONE_REGEX = "^\\+?[0-9]{7,15}$";
    static final String PHONE_MESSAGE = "must contain 7 to 15 digits, optionally starting with +";

    private DriverValidation() {
    }
}
