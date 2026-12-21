package com.devlab.fleettrack.specification;

import com.devlab.fleettrack.dto.request.VehicleFilter;
import com.devlab.fleettrack.entity.Vehicle;
import com.devlab.fleettrack.entity.enums.VehicleStatus;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class VehicleSpecification {

    private static final String STATUS = "status";
    private static final String MAKE = "make";
    private static final String MODEL = "model";
    private static final String MODEL_YEAR = "modelYear";
    private static final String ASSIGNED_DRIVER = "assignedDriver";
    private static final String ID = "id";
    private static final String VIN = "vin";
    private static final String LICENSE_PLATE = "licensePlate";

    private static final char LIKE_ESCAPE = '\\';

    private VehicleSpecification() {
    }

    public static Specification<Vehicle> fromFilter(VehicleFilter filter) {
        List<Specification<Vehicle>> specs = new ArrayList<>();

        if (filter.status() != null) {
            specs.add(hasStatus(filter.status()));
        }
        if (hasText(filter.make())) {
            specs.add(makeContains(filter.make()));
        }
        if (hasText(filter.model())) {
            specs.add(modelContains(filter.model()));
        }
        if (filter.modelYearFrom() != null) {
            specs.add(modelYearFrom(filter.modelYearFrom()));
        }
        if (filter.modelYearTo() != null) {
            specs.add(modelYearTo(filter.modelYearTo()));
        }
        if (filter.assignedDriverId() != null) {
            specs.add(assignedTo(filter.assignedDriverId()));
        }
        if (filter.unassigned() != null) {
            specs.add(filter.unassigned() ? isUnassigned() : isAssigned());
        }
        if (hasText(filter.search())) {
            specs.add(matchesSearch(filter.search()));
        }

        // Siyahı boşdursa allOf heç bir şərt qoymur, yəni bütün maşınlar qaytarılır
        return Specification.allOf(specs);
    }

    public static Specification<Vehicle> hasStatus(VehicleStatus status) {
        return (root, query, cb) -> cb.equal(root.get(STATUS), status);
    }

    public static Specification<Vehicle> makeContains(String make) {
        String pattern = containsPattern(make.trim().toLowerCase(Locale.ROOT));
        return (root, query, cb) -> cb.like(cb.lower(root.get(MAKE)), pattern, LIKE_ESCAPE);
    }

    public static Specification<Vehicle> modelContains(String model) {
        String pattern = containsPattern(model.trim().toLowerCase(Locale.ROOT));
        return (root, query, cb) -> cb.like(cb.lower(root.get(MODEL)), pattern, LIKE_ESCAPE);
    }

    public static Specification<Vehicle> modelYearFrom(int year) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get(MODEL_YEAR), year);
    }

    public static Specification<Vehicle> modelYearTo(int year) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get(MODEL_YEAR), year);
    }

    public static Specification<Vehicle> assignedTo(Long driverId) {
        return (root, query, cb) -> cb.equal(root.get(ASSIGNED_DRIVER).get(ID), driverId);
    }

    public static Specification<Vehicle> isUnassigned() {
        return (root, query, cb) -> cb.isNull(root.get(ASSIGNED_DRIVER));
    }

    public static Specification<Vehicle> isAssigned() {
        return (root, query, cb) -> cb.isNotNull(root.get(ASSIGNED_DRIVER));
    }

    public static Specification<Vehicle> matchesSearch(String search) {
        String pattern = containsPattern(search.replaceAll("\\s+", "").toUpperCase(Locale.ROOT));

        return (root, query, cb) -> cb.or(
                cb.like(root.get(VIN), pattern, LIKE_ESCAPE),
                cb.like(root.get(LICENSE_PLATE), pattern, LIKE_ESCAPE)
        );
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String containsPattern(String value) {
        return "%" + escapeLike(value) + "%";
    }

    // İstifadəçinin yazdığı "%" və "_" LIKE-da xüsusi simvol kimi yox, adi simvol kimi axtarılsın
    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
