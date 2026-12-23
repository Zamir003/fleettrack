package com.devlab.fleettrack.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class NotificationPublisher {

    public static final String CHANNEL = "fleettrack:notifications";

    private static final Logger log = LoggerFactory.getLogger(NotificationPublisher.class);

    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;

    public NotificationPublisher(StringRedisTemplate redisTemplate, JsonMapper jsonMapper) {
        this.redisTemplate = redisTemplate;
        this.jsonMapper = jsonMapper;
    }

    // Xəta çağırana ötürülmür
    public void publish(NotificationMessage message) {
        try {
            redisTemplate.convertAndSend(CHANNEL, jsonMapper.writeValueAsString(message));
        } catch (RuntimeException e) {
            log.error("Failed to publish notification: {}", message, e);
        }
    }
}
