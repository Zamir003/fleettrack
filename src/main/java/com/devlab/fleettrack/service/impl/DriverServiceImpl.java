package com.devlab.fleettrack.service.impl;

import com.devlab.fleettrack.config.CacheNames;
import com.devlab.fleettrack.dto.request.CreateDriverRequest;
import com.devlab.fleettrack.dto.request.DriverFilter;
import com.devlab.fleettrack.dto.request.UpdateDriverRequest;
import com.devlab.fleettrack.dto.request.UpdateDriverStatusRequest;
import com.devlab.fleettrack.dto.response.DriverResponse;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.entity.Driver;
import com.devlab.fleettrack.entity.enums.DriverStatus;
import com.devlab.fleettrack.exception.BusinessRuleException;
import com.devlab.fleettrack.exception.DuplicateResourceException;
import com.devlab.fleettrack.exception.ResourceNotFoundException;
import com.devlab.fleettrack.mapper.DriverMapper;
import com.devlab.fleettrack.repository.DriverRepository;
import com.devlab.fleettrack.repository.VehicleRepository;
import com.devlab.fleettrack.service.DriverService;
import com.devlab.fleettrack.specification.DriverSpecification;
import com.devlab.fleettrack.util.EmailUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class DriverServiceImpl implements DriverService {

    private static final Logger log = LoggerFactory.getLogger(DriverServiceImpl.class);

    private static final int MIN_DRIVER_AGE = 18;

    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverMapper driverMapper;

    public DriverServiceImpl(DriverRepository driverRepository,
                             VehicleRepository vehicleRepository,
                             DriverMapper driverMapper) {
        this.driverRepository = driverRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverMapper = driverMapper;
    }

    @Override
    @Transactional
    public DriverResponse create(CreateDriverRequest request) {
        String email = EmailUtils.normalize(request.email());
        String licenseNumber = normalizeLicenseNumber(request.licenseNumber());

        validateAge(request.dateOfBirth());
        if (driverRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Driver", "email", email);
        }
        if (driverRepository.existsByLicenseNumber(licenseNumber)) {
            throw new DuplicateResourceException("Driver", "licenseNumber", licenseNumber);
        }

        Driver driver = driverMapper.toEntity(request);
        applyNormalizedValues(driver, email, licenseNumber);
        Driver saved = driverRepository.save(driver);

        log.info("Driver created: id={}, licenseNumber={}", saved.getId(), saved.getLicenseNumber());
        return driverMapper.toResponse(saved);
    }

    @Override
    public PageResponse<DriverResponse> findAll(DriverFilter filter, Pageable pageable) {
        return PageResponse.from(driverRepository.findAll(DriverSpecification.fromFilter(filter), pageable)
                .map(driverMapper::toResponse));
    }

    @Override
    @Cacheable(cacheNames = CacheNames.DRIVERS, key = "#id")
    public DriverResponse findById(Long id) {
        return driverMapper.toResponse(getDriver(id));
    }

    @Override
    @Transactional
    // Maşın cavabında sürücünün adı da var, ona görə bütün maşın keşi də təmizlənir
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.DRIVERS, key = "#id"),
            @CacheEvict(cacheNames = CacheNames.VEHICLES, allEntries = true)
    })
    public DriverResponse update(Long id, UpdateDriverRequest request) {
        Driver driver = getDriver(id);

        String email = EmailUtils.normalize(request.email());
        String licenseNumber = normalizeLicenseNumber(request.licenseNumber());

        validateAge(request.dateOfBirth());
        if (driverRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateResourceException("Driver", "email", email);
        }
        if (driverRepository.existsByLicenseNumberAndIdNot(licenseNumber, id)) {
            throw new DuplicateResourceException("Driver", "licenseNumber", licenseNumber);
        }

        driverMapper.update(request, driver);
        applyNormalizedValues(driver, email, licenseNumber);

        // flush: updatedAt (@LastModifiedDate) yalnız flush zamanı yenilənir, cavabda düzgün dəyər olsun
        Driver saved = driverRepository.saveAndFlush(driver);

        log.info("Driver updated: id={}", id);
        return driverMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = CacheNames.DRIVERS, key = "#id")
    public DriverResponse updateStatus(Long id, UpdateDriverStatusRequest request) {
        Driver driver = getDriver(id);

        // ON_LEAVE-ə keçmək olar (maşınları qalır), INACTIVE isə yalnız maşınları ayrıldıqdan sonra
        if (request.status() == DriverStatus.INACTIVE && vehicleRepository.existsByAssignedDriverId(id)) {
            throw new BusinessRuleException("Unassign the driver's vehicles before making the driver INACTIVE");
        }

        driver.setStatus(request.status());
        Driver saved = driverRepository.saveAndFlush(driver);

        log.info("Driver status changed: id={}, status={}", id, saved.getStatus());
        return driverMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = CacheNames.DRIVERS, key = "#id")
    public void delete(Long id) {
        Driver driver = getDriver(id);

        // FK (ON DELETE RESTRICT) da bunu qoruyur, amma o, 422 əvəzinə ümumi 409 qaytarardı
        if (vehicleRepository.existsByAssignedDriverId(id)) {
            throw new BusinessRuleException("Unassign the driver's vehicles before deleting the driver");
        }

        driverRepository.delete(driver);

        log.info("Driver deleted: id={}", id);
    }

    private Driver getDriver(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", id));
    }

    private void validateAge(LocalDate dateOfBirth) {
        if (Period.between(dateOfBirth, LocalDate.now()).getYears() < MIN_DRIVER_AGE) {
            throw new BusinessRuleException("Driver must be at least %d years old".formatted(MIN_DRIVER_AGE));
        }
    }

    // "ab 123456 " → "AB123456": lisenziya nömrəsi boşluqsuz və böyük hərflə saxlanır
    private String normalizeLicenseNumber(String licenseNumber) {
        return licenseNumber.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    private void applyNormalizedValues(Driver driver, String email, String licenseNumber) {
        driver.setEmail(email);
        driver.setLicenseNumber(licenseNumber);
        driver.setFirstName(driver.getFirstName().trim());
        driver.setLastName(driver.getLastName().trim());

        String address = driver.getAddress();
        driver.setAddress(address == null || address.isBlank() ? null : address.trim());
    }
}
