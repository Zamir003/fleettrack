package com.devlab.fleettrack.service.impl;

import com.devlab.fleettrack.entity.Driver;
import com.devlab.fleettrack.entity.MaintenanceRecord;
import com.devlab.fleettrack.entity.Vehicle;
import com.devlab.fleettrack.entity.enums.MaintenanceStatus;
import com.devlab.fleettrack.entity.enums.VehicleStatus;
import com.devlab.fleettrack.exception.ResourceNotFoundException;
import com.devlab.fleettrack.report.PdfReport;
import com.devlab.fleettrack.repository.DriverRepository;
import com.devlab.fleettrack.repository.MaintenanceRecordRepository;
import com.devlab.fleettrack.repository.VehicleRepository;
import com.devlab.fleettrack.service.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final VehicleRepository vehicleRepository;
    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final DriverRepository driverRepository;

    public ReportServiceImpl(VehicleRepository vehicleRepository,
                             MaintenanceRecordRepository maintenanceRecordRepository,
                             DriverRepository driverRepository) {
        this.vehicleRepository = vehicleRepository;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.driverRepository = driverRepository;
    }

    @Override
    public byte[] createFleetReport() {
        List<Vehicle> vehicles = vehicleRepository.findAllByOrderByLicensePlateAsc();

        PdfReport report = new PdfReport("Fleet report");
        report.addText("Total vehicles: " + vehicles.size());
        report.addTable(List.of("Status", "Vehicles"), statusRows(vehicles));
        report.addTable(
                List.of("Plate", "Make", "Model", "Year", "Mileage (km)", "Status", "Driver", "Offline"),
                vehicleRows(vehicles));
        return report.toBytes();
    }

    @Override
    public byte[] createMaintenanceReport(Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", vehicleId));
        List<MaintenanceRecord> records = maintenanceRecordRepository
                .findByVehicleIdOrderByServiceDateDescIdDesc(vehicleId);

        PdfReport report = new PdfReport("Maintenance report");
        report.addText("Vehicle: %s, %s %s (%d)".formatted(
                vehicle.getLicensePlate(), vehicle.getMake(), vehicle.getModel(), vehicle.getModelYear()));
        report.addText("Mileage: %d km".formatted(vehicle.getMileage()));
        report.addText("Total cost: " + totalCost(records));
        report.addTable(
                List.of("Date", "Type", "Status", "Mileage (km)", "Cost", "Description"),
                maintenanceRows(records));
        return report.toBytes();
    }

    @Override
    public byte[] createDriverReport() {
        List<Driver> drivers = driverRepository.findAllByOrderByLastNameAscFirstNameAsc();

        PdfReport report = new PdfReport("Driver report");
        report.addText("Total drivers: " + drivers.size());
        report.addTable(
                List.of("Driver", "Status", "Phone", "License", "Category", "License expires", "Vehicles"),
                driverRows(drivers, platesByDriverId()));
        return report.toBytes();
    }

    private List<List<?>> statusRows(List<Vehicle> vehicles) {
        List<List<?>> rows = new ArrayList<>();
        for (VehicleStatus status : VehicleStatus.values()) {
            long count = vehicles.stream()
                    .filter(vehicle -> vehicle.getStatus() == status)
                    .count();
            rows.add(List.of(status, count));
        }
        return rows;
    }

    private List<List<?>> vehicleRows(List<Vehicle> vehicles) {
        List<List<?>> rows = new ArrayList<>();
        for (Vehicle vehicle : vehicles) {
            rows.add(Arrays.asList(
                    vehicle.getLicensePlate(),
                    vehicle.getMake(),
                    vehicle.getModel(),
                    vehicle.getModelYear(),
                    vehicle.getMileage(),
                    vehicle.getStatus(),
                    fullName(vehicle.getAssignedDriver()),
                    vehicle.isOffline() ? "Yes" : "No"));
        }
        return rows;
    }

    private List<List<?>> maintenanceRows(List<MaintenanceRecord> records) {
        List<List<?>> rows = new ArrayList<>();
        for (MaintenanceRecord record : records) {
            rows.add(Arrays.asList(
                    record.getServiceDate(),
                    record.getType(),
                    record.getStatus(),
                    record.getMileageAtService(),
                    record.getCost(),
                    record.getDescription()));
        }
        return rows;
    }

    private BigDecimal totalCost(List<MaintenanceRecord> records) {
        return records.stream()
                .filter(record -> record.getStatus() == MaintenanceStatus.COMPLETED)
                .map(MaintenanceRecord::getCost)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<List<?>> driverRows(List<Driver> drivers, Map<Long, String> platesByDriverId) {
        List<List<?>> rows = new ArrayList<>();
        for (Driver driver : drivers) {
            rows.add(Arrays.asList(
                    fullName(driver),
                    driver.getStatus(),
                    driver.getPhone(),
                    driver.getLicenseNumber(),
                    driver.getLicenseCategory(),
                    licenseExpiry(driver.getLicenseExpiryDate()),
                    // Maşını olmayan sürücü üçün null, cədvəldə "-" görünür
                    platesByDriverId.get(driver.getId())));
        }
        return rows;
    }

    private Map<Long, String> platesByDriverId() {
        return vehicleRepository.findAllByOrderByLicensePlateAsc().stream()
                .filter(vehicle -> vehicle.getAssignedDriver() != null)
                .collect(Collectors.groupingBy(
                        vehicle -> vehicle.getAssignedDriver().getId(),
                        Collectors.mapping(Vehicle::getLicensePlate, Collectors.joining(", "))));
    }

    private String licenseExpiry(LocalDate expiryDate) {
        return expiryDate.isBefore(LocalDate.now()) ? expiryDate + " (expired)" : expiryDate.toString();
    }

    private String fullName(Driver driver) {
        return driver == null ? null : driver.getFirstName() + " " + driver.getLastName();
    }
}
