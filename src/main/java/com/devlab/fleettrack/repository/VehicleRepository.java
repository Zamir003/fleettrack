package com.devlab.fleettrack.repository;

import com.devlab.fleettrack.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {

    boolean existsByVin(String vin);

    boolean existsByLicensePlate(String licensePlate);

    // Update zamanı: eyni dəyər başqa maşında varmı (maşının özü nəzərə alınmır)
    boolean existsByVinAndIdNot(String vin, Long id);

    boolean existsByLicensePlateAndIdNot(String licensePlate, Long id);

    // Sürücünün statusunu dəyişmək / silmək olarmı yoxlamaq üçün
    boolean existsByAssignedDriverId(Long driverId);

    @Override
    @EntityGraph(attributePaths = "assignedDriver")
    Optional<Vehicle> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "assignedDriver")
    Page<Vehicle> findAll(Specification<Vehicle> spec, Pageable pageable);
}
