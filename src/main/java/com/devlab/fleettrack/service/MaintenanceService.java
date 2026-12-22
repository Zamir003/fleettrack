package com.devlab.fleettrack.service;

import com.devlab.fleettrack.dto.request.CompleteMaintenanceRequest;
import com.devlab.fleettrack.dto.request.CreateMaintenanceRequest;
import com.devlab.fleettrack.dto.request.MaintenanceFilter;
import com.devlab.fleettrack.dto.request.UpdateMaintenanceRequest;
import com.devlab.fleettrack.dto.response.MaintenanceResponse;
import com.devlab.fleettrack.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface MaintenanceService {

    MaintenanceResponse create(Long vehicleId, CreateMaintenanceRequest request);

    PageResponse<MaintenanceResponse> findAll(Long vehicleId, MaintenanceFilter filter, Pageable pageable);

    MaintenanceResponse findById(Long vehicleId, Long id);

    MaintenanceResponse update(Long vehicleId, Long id, UpdateMaintenanceRequest request);

    void delete(Long vehicleId, Long id);

    MaintenanceResponse start(Long vehicleId, Long id);

    MaintenanceResponse complete(Long vehicleId, Long id, CompleteMaintenanceRequest request);

    MaintenanceResponse cancel(Long vehicleId, Long id);
}
