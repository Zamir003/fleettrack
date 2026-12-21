package com.devlab.fleettrack.service;

import com.devlab.fleettrack.dto.request.AssignDriverRequest;
import com.devlab.fleettrack.dto.request.CreateVehicleRequest;
import com.devlab.fleettrack.dto.request.UpdateVehicleRequest;
import com.devlab.fleettrack.dto.request.UpdateVehicleStatusRequest;
import com.devlab.fleettrack.dto.request.VehicleFilter;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.dto.response.VehicleResponse;
import org.springframework.data.domain.Pageable;

public interface VehicleService {

    VehicleResponse create(CreateVehicleRequest request);

    PageResponse<VehicleResponse> findAll(VehicleFilter filter, Pageable pageable);

    VehicleResponse findById(Long id);

    PageResponse<VehicleResponse> findByDriver(Long driverId, Pageable pageable);

    VehicleResponse update(Long id, UpdateVehicleRequest request);

    VehicleResponse updateStatus(Long id, UpdateVehicleStatusRequest request);

    void delete(Long id);

    VehicleResponse assignDriver(Long id, AssignDriverRequest request);

    void unassignDriver(Long id);
}
