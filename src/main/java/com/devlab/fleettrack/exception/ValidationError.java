package com.devlab.fleettrack.exception;

public record ValidationError(String field, String message) {
}
