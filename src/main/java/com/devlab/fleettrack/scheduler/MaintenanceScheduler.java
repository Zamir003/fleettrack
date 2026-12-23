package com.devlab.fleettrack.scheduler;

import com.devlab.fleettrack.config.properties.MaintenanceCheckProperties;
import com.devlab.fleettrack.entity.MaintenanceRecord;
import com.devlab.fleettrack.entity.enums.MaintenanceStatus;
import com.devlab.fleettrack.repository.MaintenanceRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class MaintenanceScheduler {

    private static final Logger log = LoggerFactory.getLogger(MaintenanceScheduler.class);

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final MaintenanceCheckProperties properties;

    public MaintenanceScheduler(MaintenanceRecordRepository maintenanceRecordRepository,
                                MaintenanceCheckProperties properties) {
        this.maintenanceRecordRepository = maintenanceRecordRepository;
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
        }
        return records.size();
    }

    private int warnUpcoming(LocalDate today) {
        List<MaintenanceRecord> records = maintenanceRecordRepository.findByStatusAndServiceDateBetween(
                MaintenanceStatus.SCHEDULED, today, today.plusDays(properties.warningDays()));

        for (MaintenanceRecord record : records) {
            log.info("Maintenance upcoming: record {}, vehicle {}, type {}, planned for {}",
                    record.getId(), record.getVehicle().getLicensePlate(), record.getType(), record.getServiceDate());
        }
        return records.size();
    }
}
