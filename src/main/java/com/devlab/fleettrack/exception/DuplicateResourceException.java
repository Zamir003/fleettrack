package com.devlab.fleettrack.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends ApiException {

    public DuplicateResourceException(String resourceName, String fieldName, Object value) {
        super(HttpStatus.CONFLICT, "%s already exists with %s: %s".formatted(resourceName, fieldName, value));
    }
}
