package com.devlab.fleettrack.repository;

import com.devlab.fleettrack.entity.VehicleLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface VehicleLocationRepository extends JpaRepository<VehicleLocation, Long>,
        JpaSpecificationExecutor<VehicleLocation> {

    // Maşının ən son koordinatı
    Optional<VehicleLocation> findFirstByVehicleIdOrderByRecordedAtDesc(Long vehicleId);
}
