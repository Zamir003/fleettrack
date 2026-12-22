package com.devlab.fleettrack.service;

import com.devlab.fleettrack.dto.request.LocationFilter;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.dto.response.VehicleLocationResponse;
import org.springframework.data.domain.Pageable;

public interface VehicleLocationService {

    PageResponse<VehicleLocationResponse> findHistory(Long vehicleId, LocationFilter filter, Pageable pageable);

    VehicleLocationResponse findLatest(Long vehicleId);

    VehicleLocationResponse updateLatest(VehicleLocationResponse location);
}
