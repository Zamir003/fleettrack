package com.devlab.fleettrack.specification;

import com.devlab.fleettrack.dto.request.MaintenanceFilter;
import com.devlab.fleettrack.entity.MaintenanceRecord;
import com.devlab.fleettrack.entity.enums.MaintenanceStatus;
import com.devlab.fleettrack.entity.enums.MaintenanceType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class MaintenanceSpecification {

    private static final String VEHICLE = "vehicle";
    private static final String ID = "id";
    private static final String TYPE = "type";
    private static final String STATUS = "status";
    private static final String SERVICE_DATE = "serviceDate";

    private MaintenanceSpecification() {
    }

    // Maşın şərti həmişə qoyulur: qeydlər yalnız URL-dəki maşın üzrə axtarılır
    public static Specification<MaintenanceRecord> fromFilter(Long vehicleId, MaintenanceFilter filter) {
        List<Specification<MaintenanceRecord>> specs = new ArrayList<>();
        specs.add(belongsTo(vehicleId));

        if (filter.type() != null) {
            specs.add(hasType(filter.type()));
        }
        if (filter.status() != null) {
            specs.add(hasStatus(filter.status()));
        }
        if (filter.serviceDateFrom() != null) {
            specs.add(serviceDateFrom(filter.serviceDateFrom()));
        }
        if (filter.serviceDateTo() != null) {
            specs.add(serviceDateTo(filter.serviceDateTo()));
        }

        return Specification.allOf(specs);
    }

    public static Specification<MaintenanceRecord> belongsTo(Long vehicleId) {
        return (root, query, cb) -> cb.equal(root.get(VEHICLE).get(ID), vehicleId);
    }

    public static Specification<MaintenanceRecord> hasType(MaintenanceType type) {
        return (root, query, cb) -> cb.equal(root.get(TYPE), type);
    }

    public static Specification<MaintenanceRecord> hasStatus(MaintenanceStatus status) {
        return (root, query, cb) -> cb.equal(root.get(STATUS), status);
    }

    public static Specification<MaintenanceRecord> serviceDateFrom(LocalDate date) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get(SERVICE_DATE), date);
    }

    public static Specification<MaintenanceRecord> serviceDateTo(LocalDate date) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get(SERVICE_DATE), date);
    }
}
