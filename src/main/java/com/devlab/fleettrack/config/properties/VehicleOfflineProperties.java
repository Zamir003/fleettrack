package com.devlab.fleettrack.config.properties;

import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "fleettrack.vehicle-offline")
public record VehicleOfflineProperties(

        @NotNull @DurationMin(seconds = 1) Duration interval,
        @NotNull @DurationMin(seconds = 1) Duration threshold
) {
}
