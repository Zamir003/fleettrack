package com.devlab.fleettrack.repository;

import com.devlab.fleettrack.entity.MaintenanceRecord;
import com.devlab.fleettrack.entity.enums.MaintenanceStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long>,
        JpaSpecificationExecutor<MaintenanceRecord> {

    // Qeyd yalnız URL-dəki maşına aiddirsə tapılır, əks halda 404
    Optional<MaintenanceRecord> findByIdAndVehicleId(Long id, Long vehicleId);

    // Maşının silinməsini qadağan etmək üçün
    boolean existsByVehicleId(Long vehicleId);

    // Maşında başqa davam edən xidmət varmı: complete-dən sonra maşını AVAILABLE etmək və
    // IN_MAINTENANCE statusunun əl ilə dəyişməsinin qarşısını almaq üçün
    boolean existsByVehicleIdAndStatus(Long vehicleId, MaintenanceStatus status);

    // Tamamlanan qeyddən başqa davam edən xidmət qalıbmı (qeydin özü sayılmasın)
    boolean existsByVehicleIdAndStatusAndIdNot(Long vehicleId, MaintenanceStatus status, Long id);

    @EntityGraph(attributePaths = "vehicle")
    List<MaintenanceRecord> findByStatusAndServiceDateBefore(MaintenanceStatus status, LocalDate date);

    @EntityGraph(attributePaths = "vehicle")
    List<MaintenanceRecord> findByStatusAndServiceDateBetween(MaintenanceStatus status, LocalDate from, LocalDate to);

    // PDF hesabat üçün: maşının bütün xidmətləri, ən yenisi əvvəldə
    List<MaintenanceRecord> findByVehicleIdOrderByServiceDateDescIdDesc(Long vehicleId);
}
