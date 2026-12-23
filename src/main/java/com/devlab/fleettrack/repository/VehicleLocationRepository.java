package com.devlab.fleettrack.repository;

import com.devlab.fleettrack.entity.VehicleLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface VehicleLocationRepository extends JpaRepository<VehicleLocation, Long>,
        JpaSpecificationExecutor<VehicleLocation> {

    // Maşının ən son koordinatı
    Optional<VehicleLocation> findFirstByVehicleIdOrderByRecordedAtDesc(Long vehicleId);

    @Modifying
    @Query("""
            delete from VehicleLocation l
            where l.recordedAt < :threshold
              and exists (select 1 from VehicleLocation newer
                          where newer.vehicle.id = l.vehicle.id
                            and newer.recordedAt > l.recordedAt)
            """)
    int deleteOlderThan(@Param("threshold") Instant threshold);
}
