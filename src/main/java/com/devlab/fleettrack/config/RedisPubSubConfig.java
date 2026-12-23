package com.devlab.fleettrack.config;

import com.devlab.fleettrack.messaging.NotificationListener;
import com.devlab.fleettrack.messaging.NotificationPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration
public class RedisPubSubConfig {

    // Redis-ə daimi qoşulu qalır və kanala mesaj düşəndə listener-in onMessage metodunu çağırır
    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(RedisConnectionFactory connectionFactory,
                                                                       NotificationListener notificationListener) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(notificationListener, new ChannelTopic(NotificationPublisher.CHANNEL));
        return container;
    }
}
