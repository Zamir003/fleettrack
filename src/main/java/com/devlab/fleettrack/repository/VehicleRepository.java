package com.devlab.fleettrack.repository;

import com.devlab.fleettrack.entity.Vehicle;
import com.devlab.fleettrack.entity.enums.VehicleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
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

    // PDF hesabat üçün: bütün maşınlar sürücüləri ilə birlikdə bir sorğuda
    @EntityGraph(attributePaths = "assignedDriver")
    List<Vehicle> findAllByOrderByLicensePlateAsc();

    // GPS simulyatoru üçün: maşının özü yox, yalnız id-si lazımdır
    @Query("select v.id from Vehicle v where v.status = :status")
    List<Long> findIdsByStatus(@Param("status") VehicleStatus status);

    // Siqnal gəldi: vaxt yenilənir və maşın artıq offline sayılmır.
    // Birbaşa UPDATE: version və updatedAt dəyişmir
    @Modifying
    @Query("update Vehicle v set v.lastSeenAt = :seenAt, v.offline = false where v.id in :ids")
    int updateLastSeenAt(@Param("ids") Collection<Long> ids, @Param("seenAt") Instant seenAt);

    // Son siqnalı threshold-dan köhnə olan, hələ offline işarələnməmiş maşınlar.
    // Heç vaxt siqnal göndərməyən maşın (lastSeenAt = null) bura düşmür
    List<Vehicle> findByStatusAndOfflineFalseAndLastSeenAtBefore(VehicleStatus status, Instant threshold);

    // lastSeenAt yenidən yoxlanır: axtarışla bu UPDATE arasında siqnal gəlibsə, maşın offline edilmir
    @Modifying
    @Query("update Vehicle v set v.offline = true where v.id in :ids and v.lastSeenAt < :threshold")
    int markOffline(@Param("ids") Collection<Long> ids, @Param("threshold") Instant threshold);
}
