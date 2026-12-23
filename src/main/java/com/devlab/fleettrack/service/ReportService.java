package com.devlab.fleettrack.service;

public interface ReportService {

    byte[] createFleetReport();

    byte[] createMaintenanceReport(Long vehicleId);

    byte[] createDriverReport();
}
