package com.devlab.fleettrack.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.ZoneId;

@Validated
@ConfigurationProperties(prefix = "fleettrack.location-cleanup")
public record LocationCleanupProperties(
        @NotBlank String cron,
        @NotNull ZoneId zone,
        @NotNull @DurationMin(minutes = 1) Duration retention
) {
}
