package com.devlab.fleettrack.service;

import com.devlab.fleettrack.dto.request.CreateDriverRequest;
import com.devlab.fleettrack.dto.request.DriverFilter;
import com.devlab.fleettrack.dto.request.UpdateDriverRequest;
import com.devlab.fleettrack.dto.request.UpdateDriverStatusRequest;
import com.devlab.fleettrack.dto.response.DriverResponse;
import com.devlab.fleettrack.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface DriverService {

    DriverResponse create(CreateDriverRequest request);

    PageResponse<DriverResponse> findAll(DriverFilter filter, Pageable pageable);

    DriverResponse findById(Long id);

    DriverResponse update(Long id, UpdateDriverRequest request);

    DriverResponse updateStatus(Long id, UpdateDriverStatusRequest request);

    void delete(Long id);
}
