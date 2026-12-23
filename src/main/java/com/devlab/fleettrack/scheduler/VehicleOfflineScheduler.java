package com.devlab.fleettrack.scheduler;

import com.devlab.fleettrack.config.properties.VehicleOfflineProperties;
import com.devlab.fleettrack.entity.Vehicle;
import com.devlab.fleettrack.entity.enums.NotificationType;
import com.devlab.fleettrack.entity.enums.VehicleStatus;
import com.devlab.fleettrack.messaging.NotificationMessage;
import com.devlab.fleettrack.messaging.NotificationPublisher;
import com.devlab.fleettrack.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class VehicleOfflineScheduler {

    private static final Logger log = LoggerFactory.getLogger(VehicleOfflineScheduler.class);

    private final VehicleRepository vehicleRepository;
    private final NotificationPublisher notificationPublisher;
    private final VehicleOfflineProperties properties;

    public VehicleOfflineScheduler(VehicleRepository vehicleRepository,
                                   NotificationPublisher notificationPublisher,
                                   VehicleOfflineProperties properties) {
        this.vehicleRepository = vehicleRepository;
        this.notificationPublisher = notificationPublisher;
        this.properties = properties;
    }

    @Scheduled(fixedRateString = "${fleettrack.vehicle-offline.interval}",
            initialDelayString = "${fleettrack.vehicle-offline.interval}")
    @Transactional
    public void detectOfflineVehicles() {
        Instant now = Instant.now();
        Instant threshold = now.minus(properties.threshold());

        List<Vehicle> vehicles = vehicleRepository
                .findByStatusAndOfflineFalseAndLastSeenAtBefore(VehicleStatus.IN_USE, threshold);
        if (vehicles.isEmpty()) {
            return;
        }

        vehicleRepository.markOffline(vehicles.stream().map(Vehicle::getId).toList(), threshold);

        for (Vehicle vehicle : vehicles) {
            log.warn("Vehicle offline: vehicle {}, last seen at {}",
                    vehicle.getLicensePlate(), vehicle.getLastSeenAt());

            // Redis kanalına göndərilir, bazaya NotificationListener yazır
            notificationPublisher.publish(new NotificationMessage(
                    NotificationType.VEHICLE_OFFLINE,
                    "Vehicle %s is offline".formatted(vehicle.getLicensePlate()),
                    vehicle.getId(),
                    now));
        }
    }
}
