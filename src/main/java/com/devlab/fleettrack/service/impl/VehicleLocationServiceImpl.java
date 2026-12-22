package com.devlab.fleettrack.service.impl;

import com.devlab.fleettrack.config.CacheNames;
import com.devlab.fleettrack.dto.request.LocationFilter;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.dto.response.VehicleLocationResponse;
import com.devlab.fleettrack.exception.ResourceNotFoundException;
import com.devlab.fleettrack.repository.VehicleLocationRepository;
import com.devlab.fleettrack.repository.VehicleRepository;
import com.devlab.fleettrack.service.VehicleLocationService;
import com.devlab.fleettrack.specification.VehicleLocationSpecification;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class VehicleLocationServiceImpl implements VehicleLocationService {

    private final VehicleLocationRepository vehicleLocationRepository;
    private final VehicleRepository vehicleRepository;

    public VehicleLocationServiceImpl(VehicleLocationRepository vehicleLocationRepository,
                                      VehicleRepository vehicleRepository) {
        this.vehicleLocationRepository = vehicleLocationRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public PageResponse<VehicleLocationResponse> findHistory(Long vehicleId, LocationFilter filter, Pageable pageable) {
        requireVehicle(vehicleId);

        return PageResponse.from(vehicleLocationRepository
                .findAll(VehicleLocationSpecification.fromFilter(vehicleId, filter), pageable)
                .map(VehicleLocationResponse::from));
    }

    @Override
    @Cacheable(cacheNames = CacheNames.LAST_LOCATIONS, key = "#vehicleId")
    public VehicleLocationResponse findLatest(Long vehicleId) {
        requireVehicle(vehicleId);

        return vehicleLocationRepository.findFirstByVehicleIdOrderByRecordedAtDesc(vehicleId)
                .map(VehicleLocationResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Location for vehicle", vehicleId));
    }

    @Override
    @CachePut(cacheNames = CacheNames.LAST_LOCATIONS, key = "#location.vehicleId()")
    public VehicleLocationResponse updateLatest(VehicleLocationResponse location) {
        return location;
    }

    private void requireVehicle(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle", vehicleId);
        }
    }
}
