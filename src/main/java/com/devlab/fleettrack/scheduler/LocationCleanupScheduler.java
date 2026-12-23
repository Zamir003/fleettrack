package com.devlab.fleettrack.scheduler;

import com.devlab.fleettrack.config.properties.LocationCleanupProperties;
import com.devlab.fleettrack.repository.VehicleLocationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class LocationCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(LocationCleanupScheduler.class);

    private final VehicleLocationRepository vehicleLocationRepository;
    private final LocationCleanupProperties properties;

    public LocationCleanupScheduler(VehicleLocationRepository vehicleLocationRepository,
                                    LocationCleanupProperties properties) {
        this.vehicleLocationRepository = vehicleLocationRepository;
        this.properties = properties;
    }

    @Scheduled(cron = "${fleettrack.location-cleanup.cron}", zone = "${fleettrack.location-cleanup.zone}")
    @Transactional
    public void deleteOldLocations() {
        Instant threshold = Instant.now().minus(properties.retention());

        // Hər maşının ən son yeri köhnə olsa da silinmir (şərt sorğunun içindədir)
        int deletedCount = vehicleLocationRepository.deleteOlderThan(threshold);

        log.info("Location cleanup finished: {} record(s) older than {} deleted", deletedCount, threshold);
    }
}
