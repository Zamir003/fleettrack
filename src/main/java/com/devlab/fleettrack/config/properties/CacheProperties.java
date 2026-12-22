package com.devlab.fleettrack.config.properties;

import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "fleettrack.cache")
public record CacheProperties(
        @NotNull @DurationMin(seconds = 1) Duration vehiclesTtl,
        @NotNull @DurationMin(seconds = 1) Duration driversTtl,
        @NotNull @DurationMin(seconds = 1) Duration lastLocationsTtl
) {
}
