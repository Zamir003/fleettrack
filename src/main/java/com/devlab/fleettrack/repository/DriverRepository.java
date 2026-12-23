package com.devlab.fleettrack.repository;

import com.devlab.fleettrack.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface DriverRepository extends JpaRepository<Driver, Long>, JpaSpecificationExecutor<Driver> {

    boolean existsByEmail(String email);

    boolean existsByLicenseNumber(String licenseNumber);

    // Update zamanı: eyni dəyər başqa sürücüdə varmı (sürücünün özü nəzərə alınmır)
    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByLicenseNumberAndIdNot(String licenseNumber, Long id);

    // PDF hesabat üçün: bütün sürücülər, soyada və ada görə
    List<Driver> findAllByOrderByLastNameAscFirstNameAsc();
}
