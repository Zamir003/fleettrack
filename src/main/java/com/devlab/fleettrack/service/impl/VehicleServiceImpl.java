package com.devlab.fleettrack.service.impl;

import com.devlab.fleettrack.config.CacheNames;
import com.devlab.fleettrack.dto.request.AssignDriverRequest;
import com.devlab.fleettrack.dto.request.CreateVehicleRequest;
import com.devlab.fleettrack.dto.request.UpdateVehicleRequest;
import com.devlab.fleettrack.dto.request.UpdateVehicleStatusRequest;
import com.devlab.fleettrack.dto.request.VehicleFilter;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.dto.response.VehicleResponse;
import com.devlab.fleettrack.entity.Driver;
import com.devlab.fleettrack.entity.Vehicle;
import com.devlab.fleettrack.entity.enums.DriverStatus;
import com.devlab.fleettrack.entity.enums.MaintenanceStatus;
import com.devlab.fleettrack.entity.enums.VehicleStatus;
import com.devlab.fleettrack.exception.BusinessRuleException;
import com.devlab.fleettrack.exception.DuplicateResourceException;
import com.devlab.fleettrack.exception.ResourceNotFoundException;
import com.devlab.fleettrack.mapper.VehicleMapper;
import com.devlab.fleettrack.repository.DriverRepository;
import com.devlab.fleettrack.repository.MaintenanceRecordRepository;
import com.devlab.fleettrack.repository.VehicleRepository;
import com.devlab.fleettrack.service.VehicleService;
import com.devlab.fleettrack.specification.VehicleSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class VehicleServiceImpl implements VehicleService {

    private static final Logger log = LoggerFactory.getLogger(VehicleServiceImpl.class);

    private static final int MIN_MODEL_YEAR = 1900;

    // IN_MAINTENANCE / OUT_OF_SERVICE / RETIRED maşına sürücü təhkim olunmur
    private static final Set<VehicleStatus> ASSIGNABLE_STATUSES = EnumSet.of(VehicleStatus.AVAILABLE, VehicleStatus.IN_USE);

    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final VehicleMapper vehicleMapper;

    public VehicleServiceImpl(VehicleRepository vehicleRepository,
                              DriverRepository driverRepository,
                              MaintenanceRecordRepository maintenanceRecordRepository,
                              VehicleMapper vehicleMapper) {
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.vehicleMapper = vehicleMapper;
    }

    @Override
    @Transactional
    public VehicleResponse create(CreateVehicleRequest request) {
        String vin = normalizeIdentifier(request.vin());
        String licensePlate = normalizeIdentifier(request.licensePlate());

        validateModelYear(request.modelYear());
        if (vehicleRepository.existsByVin(vin)) {
            throw new DuplicateResourceException("Vehicle", "vin", vin);
        }
        if (vehicleRepository.existsByLicensePlate(licensePlate)) {
            throw new DuplicateResourceException("Vehicle", "licensePlate", licensePlate);
        }

        Vehicle vehicle = vehicleMapper.toEntity(request);
        applyNormalizedValues(vehicle, vin, licensePlate);
        Vehicle saved = vehicleRepository.save(vehicle);

        log.info("Vehicle created: id={}, vin={}", saved.getId(), saved.getVin());
        return vehicleMapper.toResponse(saved);
    }

    @Override
    public PageResponse<VehicleResponse> findAll(VehicleFilter filter, Pageable pageable) {
        return PageResponse.from(vehicleRepository.findAll(VehicleSpecification.fromFilter(filter), pageable)
                .map(vehicleMapper::toResponse));
    }

    @Override
    // Cavabda təhkim olunmuş sürücünün adı da var, o da maşınla birlikdə keşlənir
    @Cacheable(cacheNames = CacheNames.VEHICLES, key = "#id")
    public VehicleResponse findById(Long id) {
        return vehicleMapper.toResponse(getVehicle(id));
    }

    @Override
    public PageResponse<VehicleResponse> findByDriver(Long driverId, Pageable pageable) {
        // Mövcud olmayan sürücü üçün boş siyahı yox, 404 qaytarılsın
        if (!driverRepository.existsById(driverId)) {
            throw new ResourceNotFoundException("Driver", driverId);
        }

        return PageResponse.from(vehicleRepository.findAll(VehicleSpecification.assignedTo(driverId), pageable)
                .map(vehicleMapper::toResponse));
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = CacheNames.VEHICLES, key = "#id")
    public VehicleResponse update(Long id, UpdateVehicleRequest request) {
        Vehicle vehicle = getVehicle(id);

        String vin = normalizeIdentifier(request.vin());
        String licensePlate = normalizeIdentifier(request.licensePlate());

        validateModelYear(request.modelYear());

        if (request.mileage() < vehicle.getMileage()) {
            throw new BusinessRuleException("Mileage cannot be decreased (current: %d km)".formatted(vehicle.getMileage()));
        }
        if (vehicleRepository.existsByVinAndIdNot(vin, id)) {
            throw new DuplicateResourceException("Vehicle", "vin", vin);
        }
        if (vehicleRepository.existsByLicensePlateAndIdNot(licensePlate, id)) {
            throw new DuplicateResourceException("Vehicle", "licensePlate", licensePlate);
        }

        vehicleMapper.update(request, vehicle);
        applyNormalizedValues(vehicle, vin, licensePlate);

        // flush: updatedAt (@LastModifiedDate) və version yalnız flush zamanı yenilənir
        Vehicle saved = vehicleRepository.saveAndFlush(vehicle);

        log.info("Vehicle updated: id={}", id);
        return vehicleMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = CacheNames.VEHICLES, key = "#id")
    public VehicleResponse updateStatus(Long id, UpdateVehicleStatusRequest request) {
        Vehicle vehicle = getVehicle(id);
        VehicleStatus newStatus = request.status();

        if (newStatus == VehicleStatus.IN_USE) {
            throw new BusinessRuleException("Status IN_USE is set automatically when a driver is assigned");
        }
        if (vehicle.getAssignedDriver() != null) {
            throw new BusinessRuleException("Unassign the driver before changing the vehicle status");
        }
        // IN_MAINTENANCE statusundan yalnız xidmətin tamamlanması ilə çıxılır
        if (maintenanceRecordRepository.existsByVehicleIdAndStatus(id, MaintenanceStatus.IN_PROGRESS)) {
            throw new BusinessRuleException("Vehicle has maintenance in progress; complete it to change the status");
        }

        vehicle.setStatus(newStatus);
        Vehicle saved = vehicleRepository.saveAndFlush(vehicle);

        log.info("Vehicle status changed: id={}, status={}", id, saved.getStatus());
        return vehicleMapper.toResponse(saved);
    }

    @Override
    @Transactional
    // Maşınla birlikdə onun son yeri də keşdən silinir
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.VEHICLES, key = "#id"),
            @CacheEvict(cacheNames = CacheNames.LAST_LOCATIONS, key = "#id")
    })
    public void delete(Long id) {
        Vehicle vehicle = getVehicle(id);

        if (vehicle.getAssignedDriver() != null) {
            throw new BusinessRuleException("Unassign the driver before deleting the vehicle");
        }
        // Tarixçə itməsin: belə maşın silinmir, RETIRED edilir (bazada da ON DELETE RESTRICT var)
        if (maintenanceRecordRepository.existsByVehicleId(id)) {
            throw new BusinessRuleException("Vehicle has maintenance history and cannot be deleted; set its status to RETIRED instead");
        }

        vehicleRepository.delete(vehicle);

        log.info("Vehicle deleted: id={}", id);
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = CacheNames.VEHICLES, key = "#id")
    public VehicleResponse assignDriver(Long id, AssignDriverRequest request) {
        Vehicle vehicle = getVehicle(id);
        Driver driver = driverRepository.findById(request.driverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver", request.driverId()));

        // Eyni sürücü təkrar təhkim olunursa heç nə dəyişmir (idempotent PUT)
        Driver current = vehicle.getAssignedDriver();
        if (current != null && current.getId().equals(driver.getId())) {
            return vehicleMapper.toResponse(vehicle);
        }

        // ON_LEAVE sürücünün köhnə maşınları qalır, amma yeni maşın verilmir
        if (driver.getStatus() != DriverStatus.ACTIVE) {
            throw new BusinessRuleException("Only ACTIVE drivers can be assigned (driver status: %s)"
                    .formatted(driver.getStatus()));
        }
        // AVAILABLE: boş maşın; IN_USE: başqa sürücüsü var, yeni sürücü onu əvəz edir
        if (!ASSIGNABLE_STATUSES.contains(vehicle.getStatus())) {
            throw new BusinessRuleException("Driver cannot be assigned to a vehicle with status %s"
                    .formatted(vehicle.getStatus()));
        }

        vehicle.setAssignedDriver(driver);
        vehicle.setStatus(VehicleStatus.IN_USE);
        Vehicle saved = vehicleRepository.saveAndFlush(vehicle);

        if (current != null) {
            log.info("Vehicle driver replaced: vehicleId={}, oldDriverId={}, newDriverId={}",
                    id, current.getId(), driver.getId());
        } else {
            log.info("Driver assigned to vehicle: vehicleId={}, driverId={}", id, driver.getId());
        }
        return vehicleMapper.toResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = CacheNames.VEHICLES, key = "#id")
    public void unassignDriver(Long id) {
        Vehicle vehicle = getVehicle(id);

        // Sürücü yoxdursa heç nə etmir (idempotent DELETE)
        Driver current = vehicle.getAssignedDriver();
        if (current == null) {
            return;
        }

        vehicle.setAssignedDriver(null);
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        vehicleRepository.saveAndFlush(vehicle);

        log.info("Driver unassigned from vehicle: vehicleId={}, driverId={}", id, current.getId());
    }

    private Vehicle getVehicle(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
    }

    private void validateModelYear(int modelYear) {
        int maxModelYear = Year.now().getValue() + 1;
        if (modelYear < MIN_MODEL_YEAR || modelYear > maxModelYear) {
            throw new BusinessRuleException("Model year must be between %d and %d".formatted(MIN_MODEL_YEAR, maxModelYear));
        }
    }

    // "1hg cm82 633a004352" → "1HGCM82633A004352", "10 ab 123" → "10AB123"
    private String normalizeIdentifier(String value) {
        return value.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    private void applyNormalizedValues(Vehicle vehicle, String vin, String licensePlate) {
        vehicle.setVin(vin);
        vehicle.setLicensePlate(licensePlate);
        vehicle.setMake(vehicle.getMake().trim());
        vehicle.setModel(vehicle.getModel().trim());
    }
}
