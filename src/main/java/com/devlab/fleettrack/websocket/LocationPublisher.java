package com.devlab.fleettrack.websocket;

import com.devlab.fleettrack.dto.response.VehicleLocationResponse;
import com.devlab.fleettrack.entity.VehicleLocation;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LocationPublisher {

    // bir mesajda bütün maşınların siyahısı
    private static final String FLEET_TOPIC = "/topic/fleet/locations";

    // Bir maşın: %d yerinə maşının id-si yazılır, məs. /topic/vehicles/5/location
    private static final String VEHICLE_TOPIC = "/topic/vehicles/%d/location";

    private final SimpMessagingTemplate messagingTemplate;

    public LocationPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publish(List<VehicleLocation> locations) {
        List<VehicleLocationResponse> messages = locations.stream()
                .map(VehicleLocationResponse::from)
                .toList();

        messagingTemplate.convertAndSend(FLEET_TOPIC, messages);

        for (VehicleLocationResponse message : messages) {
            messagingTemplate.convertAndSend(VEHICLE_TOPIC.formatted(message.vehicleId()), message);
        }
    }
}
