package com.devlab.fleettrack.messaging;

import com.devlab.fleettrack.dto.response.NotificationResponse;
import com.devlab.fleettrack.entity.Notification;
import com.devlab.fleettrack.repository.NotificationRepository;
import com.devlab.fleettrack.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class NotificationListener implements MessageListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    // Bütün bildirişlər bir ortaq WebSocket kanalına göndərilir
    private static final String TOPIC = "/topic/notifications";

    private final NotificationRepository notificationRepository;
    private final VehicleRepository vehicleRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final JsonMapper jsonMapper;

    public NotificationListener(NotificationRepository notificationRepository,
                                VehicleRepository vehicleRepository,
                                SimpMessagingTemplate messagingTemplate,
                                JsonMapper jsonMapper) {
        this.notificationRepository = notificationRepository;
        this.vehicleRepository = vehicleRepository;
        this.messagingTemplate = messagingTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            NotificationMessage notification = jsonMapper.readValue(message.getBody(), NotificationMessage.class);
            Notification saved = save(notification);
            log.debug("Notification saved: {}", notification);

            // Yalnız bazaya yazılandan sonra ekrana göndərilir: yazılmasa, bura çatmır
            messagingTemplate.convertAndSend(TOPIC, NotificationResponse.from(saved));
        } catch (RuntimeException e) {
            // Korlanmış mesaj və ya silinmiş maşın: log-a yazılır, növbəti mesajlar işləməyə davam edir
            log.error("Failed to process notification message", e);
        }
    }

    private Notification save(NotificationMessage notification) {
        return notificationRepository.save(new Notification(
                notification.type(),
                notification.message(),
                vehicleRepository.getReferenceById(notification.vehicleId()),
                notification.createdAt()));
    }
}
