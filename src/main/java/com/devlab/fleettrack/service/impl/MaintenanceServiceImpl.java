package com.devlab.fleettrack.service.impl;

import com.devlab.fleettrack.config.CacheNames;
import com.devlab.fleettrack.dto.request.CompleteMaintenanceRequest;
import com.devlab.fleettrack.dto.request.CreateMaintenanceRequest;
import com.devlab.fleettrack.dto.request.MaintenanceFilter;
import com.devlab.fleettrack.dto.request.UpdateMaintenanceRequest;
import com.devlab.fleettrack.dto.response.MaintenanceResponse;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.entity.MaintenanceRecord;
import com.devlab.fleettrack.entity.Vehicle;
import com.devlab.fleettrack.entity.enums.MaintenanceStatus;
import com.devlab.fleettrack.entity.enums.VehicleStatus;
import com.devlab.fleettrack.exception.BusinessRuleException;
import com.devlab.fleettrack.exception.ResourceNotFoundException;
import com.devlab.fleettrack.mapper.MaintenanceMapper;
import com.devlab.fleettrack.repository.MaintenanceRecordRepository;
import com.devlab.fleettrack.repository.VehicleRepository;
import com.devlab.fleettrack.service.MaintenanceService;
import com.devlab.fleettrack.specification.MaintenanceSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class MaintenanceServiceImpl implements MaintenanceService {

    private static final Logger log = LoggerFactory.getLogger(MaintenanceServiceImpl.class);

    private static final Set<MaintenanceStatus> INITIAL_STATUSES = EnumSet.of(MaintenanceStatus.SCHEDULED, MaintenanceStatus.COMPLETED);

    // Hələ başlamamış xidmət: başladıla və ya ləğv oluna bilər
    private static final Set<MaintenanceStatus> STARTABLE_STATUSES = EnumSet.of(MaintenanceStatus.SCHEDULED, MaintenanceStatus.OVERDUE);
    private static final Set<MaintenanceStatus> CANCELLABLE_STATUSES = STARTABLE_STATUSES;

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final VehicleRepository vehicleRepository;
    private final MaintenanceMapper maintenanceMapper;

    public MaintenanceServiceImpl(MaintenanceRecordRepository maintenanceRecordRepository,
                                  VehicleRepository vehicleRepository,
                                  MaintenanceMapper maintenanceMapper) {
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.vehicleRepository = vehicleRepository;
        this.maintenanceMapper = maintenanceMapper;
    }

    @Override
    @Transactional
    public MaintenanceResponse create(Long vehicleId, CreateMaintenanceRequest request) {
        Vehicle vehicle = getVehicle(vehicleId);

        if (vehicle.getStatus() == VehicleStatus.RETIRED) {
            throw new BusinessRuleException("Maintenance records cannot be added to a RETIRED vehicle");
        }

        MaintenanceStatus status = request.status() != null ? request.status() : MaintenanceStatus.SCHEDULED;
        if (!INITIAL_STATUSES.contains(status)) {
            throw new BusinessRuleException("New maintenance record status must be SCHEDULED or COMPLETED (requested: %s)"
                    .formatted(status));
        }

        validate(status, request.serviceDate(), request.mileageAtService(), request.nextDueDate(), request.nextDueMileage());

        MaintenanceRecord record = maintenanceMapper.toEntity(request);
        record.setVehicle(vehicle);
        record.setStatus(status);
        normalizeDescription(record);
        MaintenanceRecord saved = maintenanceRecordRepository.save(record);

        log.info("Maintenance record created: id={}, vehicleId={}, type={}, status={}",
                saved.getId(), vehicleId, saved.getType(), saved.getStatus());
        return maintenanceMapper.toResponse(saved);
    }

    @Override
    public PageResponse<MaintenanceResponse> findAll(Long vehicleId, MaintenanceFilter filter, Pageable pageable) {
        // Mövcud olmayan maşın üçün boş siyahı yox, 404 qaytarılsın
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle", vehicleId);
        }

        return PageResponse.from(maintenanceRecordRepository.findAll(MaintenanceSpecification.fromFilter(vehicleId, filter), pageable)
                .map(maintenanceMapper::toResponse));
    }

    @Override
    public MaintenanceResponse findById(Long vehicleId, Long id) {
        return maintenanceMapper.toResponse(getRecord(vehicleId, id));
    }

    @Override
    @Transactional
    public MaintenanceResponse update(Long vehicleId, Long id, UpdateMaintenanceRequest request) {
        MaintenanceRecord record = getRecord(vehicleId, id);

        validate(record.getStatus(), request.serviceDate(), request.mileageAtService(),
                request.nextDueDate(), request.nextDueMileage());

        maintenanceMapper.update(request, record);
        normalizeDescription(record);

        // flush: updatedAt (@LastModifiedDate) yalnız flush zamanı yenilənir
        MaintenanceRecord saved = maintenanceRecordRepository.saveAndFlush(record);

        log.info("Maintenance record updated: id={}, vehicleId={}", id, vehicleId);
        return maintenanceMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long vehicleId, Long id) {
        MaintenanceRecord record = getRecord(vehicleId, id);

        // Davam edən xidmət silinsə maşın IN_MAINTENANCE statusunda ilişib qalar
        if (record.getStatus() == MaintenanceStatus.IN_PROGRESS) {
            throw new BusinessRuleException("Maintenance in progress cannot be deleted; complete it first");
        }

        maintenanceRecordRepository.delete(record);

        log.info("Maintenance record deleted: id={}, vehicleId={}", id, vehicleId);
    }

    @Override
    @Transactional
    // Maşının statusu dəyişir. Açar qeydin yox, maşının id-sidir
    @CacheEvict(cacheNames = CacheNames.VEHICLES, key = "#vehicleId")
    public MaintenanceResponse start(Long vehicleId, Long id) {
        MaintenanceRecord record = getRecord(vehicleId, id);
        requireStatus(record, STARTABLE_STATUSES, "started");

        Vehicle vehicle = record.getVehicle();
        if (vehicle.getAssignedDriver() != null) {
            throw new BusinessRuleException("Unassign the driver before starting maintenance");
        }
        if (vehicle.getStatus() == VehicleStatus.RETIRED) {
            throw new BusinessRuleException("Maintenance cannot be started on a RETIRED vehicle");
        }

        record.setStatus(MaintenanceStatus.IN_PROGRESS);
        vehicle.setStatus(VehicleStatus.IN_MAINTENANCE);

        // Maşının version-u yoxlanır: paralel dəyişiklik varsa 409
        vehicleRepository.saveAndFlush(vehicle);
        MaintenanceRecord saved = maintenanceRecordRepository.saveAndFlush(record);

        log.info("Maintenance started: id={}, vehicleId={}", id, vehicleId);
        return maintenanceMapper.toResponse(saved);
    }

    @Override
    @Transactional
    // Maşının statusu və yürüşü dəyişə bilər
    @CacheEvict(cacheNames = CacheNames.VEHICLES, key = "#vehicleId")
    public MaintenanceResponse complete(Long vehicleId, Long id, CompleteMaintenanceRequest request) {
        MaintenanceRecord record = getRecord(vehicleId, id);
        requireStatus(record, EnumSet.of(MaintenanceStatus.IN_PROGRESS), "completed");

        // nextDue* dəyərləri faktiki tarix və yürüşlə yenidən yoxlanır
        validate(MaintenanceStatus.COMPLETED, request.serviceDate(), request.mileageAtService(),
                record.getNextDueDate(), record.getNextDueMileage());

        record.setServiceDate(request.serviceDate());
        record.setMileageAtService(request.mileageAtService());
        if (request.cost() != null) {
            record.setCost(request.cost());
        }
        record.setStatus(MaintenanceStatus.COMPLETED);

        Vehicle vehicle = record.getVehicle();
        boolean vehicleChanged = false;

        // Yürüş heç vaxt azalmır, yalnız artırsa yenilənir
        if (request.mileageAtService() > vehicle.getMileage()) {
            vehicle.setMileage(request.mileageAtService());
            vehicleChanged = true;
        }
        // Maşında başqa davam edən xidmət yoxdursa istifadəyə qayıdır
        if (vehicle.getStatus() == VehicleStatus.IN_MAINTENANCE
                && !maintenanceRecordRepository.existsByVehicleIdAndStatusAndIdNot(vehicleId, MaintenanceStatus.IN_PROGRESS, id)) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleChanged = true;
        }
        if (vehicleChanged) {
            vehicleRepository.saveAndFlush(vehicle);
        }

        MaintenanceRecord saved = maintenanceRecordRepository.saveAndFlush(record);

        log.info("Maintenance completed: id={}, vehicleId={}, vehicleStatus={}, vehicleMileage={}",
                id, vehicleId, vehicle.getStatus(), vehicle.getMileage());
        return maintenanceMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public MaintenanceResponse cancel(Long vehicleId, Long id) {
        MaintenanceRecord record = getRecord(vehicleId, id);
        requireStatus(record, CANCELLABLE_STATUSES, "cancelled");

        record.setStatus(MaintenanceStatus.CANCELLED);
        MaintenanceRecord saved = maintenanceRecordRepository.saveAndFlush(record);

        log.info("Maintenance cancelled: id={}, vehicleId={}", id, vehicleId);
        return maintenanceMapper.toResponse(saved);
    }

    private void requireStatus(MaintenanceRecord record, Set<MaintenanceStatus> allowed, String action) {
        if (!allowed.contains(record.getStatus())) {
            throw new BusinessRuleException("Maintenance with status %s cannot be %s (allowed: %s)"
                    .formatted(record.getStatus(), action, allowed));
        }
    }

    private Vehicle getVehicle(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
    }

    // Qeyd başqa maşına aiddirsə də 404: maşın mövcud deyilsə əvvəlcə onu bildiririk
    private MaintenanceRecord getRecord(Long vehicleId, Long id) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle", vehicleId);
        }
        return maintenanceRecordRepository.findByIdAndVehicleId(id, vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Maintenance record not found with id: %s for vehicle: %s".formatted(id, vehicleId)));
    }

    private void validate(MaintenanceStatus status, LocalDate serviceDate, Integer mileageAtService,
                          LocalDate nextDueDate, Integer nextDueMileage) {
        if (status == MaintenanceStatus.COMPLETED) {
            if (serviceDate.isAfter(LocalDate.now())) {
                throw new BusinessRuleException("Service date of a completed maintenance cannot be in the future");
            }
            if (mileageAtService == null) {
                throw new BusinessRuleException("Mileage at service is required for a completed maintenance");
            }
        }
        if (nextDueDate != null && !nextDueDate.isAfter(serviceDate)) {
            throw new BusinessRuleException("Next due date must be after the service date");
        }
        if (nextDueMileage != null && mileageAtService != null && nextDueMileage <= mileageAtService) {
            throw new BusinessRuleException("Next due mileage must be greater than the mileage at service");
        }
    }

    private void normalizeDescription(MaintenanceRecord record) {
        String description = record.getDescription();
        record.setDescription(description == null || description.isBlank() ? null : description.trim());
    }
}
