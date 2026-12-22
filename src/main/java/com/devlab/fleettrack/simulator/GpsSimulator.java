package com.devlab.fleettrack.simulator;

import com.devlab.fleettrack.dto.response.VehicleLocationResponse;
import com.devlab.fleettrack.entity.VehicleLocation;
import com.devlab.fleettrack.entity.enums.VehicleStatus;
import com.devlab.fleettrack.repository.VehicleLocationRepository;
import com.devlab.fleettrack.repository.VehicleRepository;
import com.devlab.fleettrack.service.VehicleLocationService;
import com.devlab.fleettrack.websocket.LocationPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Component
@ConditionalOnProperty(name = "fleettrack.simulator.enabled", havingValue = "true")
public class GpsSimulator {

    private static final Logger log = LoggerFactory.getLogger(GpsSimulator.class);

    private static final Position START = new Position(40.409264, 49.867092);

    // Bir addımda ən çox dəyişmə, dərəcə ilə (təxminən 50 metr)
    private static final double MAX_STEP = 0.0005;

    private final VehicleRepository vehicleRepository;
    private final VehicleLocationRepository vehicleLocationRepository;
    private final VehicleLocationService vehicleLocationService;
    private final LocationPublisher locationPublisher;

    // Maşının id-si → son yeri. Yalnız yaddaşdadır, app yenidən qalxanda sıfırlanır
    private final Map<Long, Position> positions = new ConcurrentHashMap<>();

    public GpsSimulator(VehicleRepository vehicleRepository,
                        VehicleLocationRepository vehicleLocationRepository,
                        VehicleLocationService vehicleLocationService,
                        LocationPublisher locationPublisher) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleLocationRepository = vehicleLocationRepository;
        this.vehicleLocationService = vehicleLocationService;
        this.locationPublisher = locationPublisher;
    }

    @Scheduled(fixedRateString = "${fleettrack.simulator.interval}")
    @Transactional
    public void moveVehicles() {
        List<Long> vehicleIds = vehicleRepository.findIdsByStatus(VehicleStatus.IN_USE);
        if (vehicleIds.isEmpty()) {
            return;
        }

        Instant now = Instant.now();
        List<VehicleLocation> locations = vehicleIds.stream()
                .map(vehicleId -> nextLocation(vehicleId, now))
                .toList();

        vehicleLocationRepository.saveAll(locations);
        vehicleRepository.updateLastSeenAt(vehicleIds, now);

        // Hər maşının son yeri Redis-də yenilənir
        locations.forEach(location -> vehicleLocationService.updateLatest(VehicleLocationResponse.from(location)));

        // Bazaya yazılandan sonra WebSocket abunəçilərinə göndərilir
        locationPublisher.publish(locations);

        log.debug("GPS simulator moved {} vehicle(s)", vehicleIds.size());
    }

    private VehicleLocation nextLocation(Long vehicleId, Instant recordedAt) {
        Position position = move(positions.getOrDefault(vehicleId, START));
        positions.put(vehicleId, position);

        return new VehicleLocation(vehicleRepository.getReferenceById(vehicleId),
                position.latitude(), position.longitude(), recordedAt);
    }

    private Position move(Position current) {
        return new Position(current.latitude() + randomStep(), current.longitude() + randomStep());
    }

    // -MAX_STEP ilə +MAX_STEP arasında təsadüfi ədəd
    private double randomStep() {
        return ThreadLocalRandom.current().nextDouble(-MAX_STEP, MAX_STEP);
    }

    private record Position(double latitude, double longitude) {
    }
}
