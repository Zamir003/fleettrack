package com.devlab.fleettrack.specification;

import com.devlab.fleettrack.dto.request.LocationFilter;
import com.devlab.fleettrack.entity.VehicleLocation;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class VehicleLocationSpecification {

    private static final String VEHICLE = "vehicle";
    private static final String ID = "id";
    private static final String RECORDED_AT = "recordedAt";

    private VehicleLocationSpecification() {
    }

    // Maşın şərti həmişə qoyulur, vaxt aralığı isə könüllüdür
    public static Specification<VehicleLocation> fromFilter(Long vehicleId, LocationFilter filter) {
        List<Specification<VehicleLocation>> specs = new ArrayList<>();
        specs.add(belongsTo(vehicleId));

        if (filter.from() != null) {
            specs.add(recordedFrom(filter.from()));
        }
        if (filter.to() != null) {
            specs.add(recordedTo(filter.to()));
        }

        return Specification.allOf(specs);
    }

    public static Specification<VehicleLocation> belongsTo(Long vehicleId) {
        return (root, query, cb) -> cb.equal(root.get(VEHICLE).get(ID), vehicleId);
    }

    public static Specification<VehicleLocation> recordedFrom(Instant from) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get(RECORDED_AT), from);
    }

    public static Specification<VehicleLocation> recordedTo(Instant to) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get(RECORDED_AT), to);
    }
}
