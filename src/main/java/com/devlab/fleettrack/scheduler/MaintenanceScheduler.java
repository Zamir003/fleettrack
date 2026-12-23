package com.devlab.fleettrack.scheduler;

import com.devlab.fleettrack.config.properties.MaintenanceCheckProperties;
import com.devlab.fleettrack.entity.MaintenanceRecord;
import com.devlab.fleettrack.entity.enums.MaintenanceStatus;
import com.devlab.fleettrack.entity.enums.NotificationType;
import com.devlab.fleettrack.messaging.NotificationMessage;
import com.devlab.fleettrack.messaging.NotificationPublisher;
import com.devlab.fleettrack.repository.MaintenanceRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Component
public class MaintenanceScheduler {

    private static final Logger log = LoggerFactory.getLogger(MaintenanceScheduler.class);

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final NotificationPublisher notificationPublisher;
    private final MaintenanceCheckProperties properties;

    public MaintenanceScheduler(MaintenanceRecordRepository maintenanceRecordRepository,
                                NotificationPublisher notificationPublisher,
                                MaintenanceCheckProperties properties) {
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.notificationPublisher = notificationPublisher;
        this.properties = properties;
    }

    @Scheduled(cron = "${fleettrack.maintenance-check.cron}", zone = "${fleettrack.maintenance-check.zone}")
    @Transactional
    public void checkMaintenance() {
        LocalDate today = LocalDate.now(properties.zone());

        int overdueCount = markOverdue(today);
        int upcomingCount = warnUpcoming(today);

        log.info("Maintenance check finished: {} overdue, {} upcoming", overdueCount, upcomingCount);
    }

    private int markOverdue(LocalDate today) {
        List<MaintenanceRecord> records = maintenanceRecordRepository
                .findByStatusAndServiceDateBefore(MaintenanceStatus.SCHEDULED, today);

        for (MaintenanceRecord record : records) {
            record.setStatus(MaintenanceStatus.OVERDUE);
            log.warn("Maintenance overdue: record {}, vehicle {}, type {}, planned for {}",
                    record.getId(), record.getVehicle().getLicensePlate(), record.getType(), record.getServiceDate());

            notify(record, NotificationType.MAINTENANCE_OVERDUE, "%s for vehicle %s is overdue (planned for %s)");
        }
        return records.size();
    }

    private int warnUpcoming(LocalDate today) {
        List<MaintenanceRecord> records = maintenanceRecordRepository.findByStatusAndServiceDateBetween(
                MaintenanceStatus.SCHEDULED, today, today.plusDays(properties.warningDays()));

        for (MaintenanceRecord record : records) {
            log.info("Maintenance upcoming: record {}, vehicle {}, type {}, planned for {}",
                    record.getId(), record.getVehicle().getLicensePlate(), record.getType(), record.getServiceDate());

            // Status dəyişmədiyi üçün bu bildiriş xidmət gününə qədər hər gün təkrarlanır
            notify(record, NotificationType.MAINTENANCE_DUE, "%s for vehicle %s is due on %s");
        }
        return records.size();
    }

    private void notify(MaintenanceRecord record, NotificationType type, String text) {
        notificationPublisher.publish(new NotificationMessage(
                type,
                text.formatted(record.getType(), record.getVehicle().getLicensePlate(), record.getServiceDate()),
                record.getVehicle().getId(),
                Instant.now()));
    }
}
