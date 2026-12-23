package com.devlab.fleettrack.config.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.ZoneId;

@Validated
@ConfigurationProperties(prefix = "fleettrack.maintenance-check")
public record MaintenanceCheckProperties(
        @NotBlank String cron,
        @NotNull ZoneId zone,
        @Min(1) int warningDays
) {
}
