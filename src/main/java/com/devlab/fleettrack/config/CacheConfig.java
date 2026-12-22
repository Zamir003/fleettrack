package com.devlab.fleettrack.config;

import com.devlab.fleettrack.config.properties.CacheProperties;
import com.devlab.fleettrack.dto.response.DriverResponse;
import com.devlab.fleettrack.dto.response.VehicleLocationResponse;
import com.devlab.fleettrack.dto.response.VehicleResponse;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.data.redis.cache.BatchStrategies;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import java.time.Duration;

// order: keş tranzaksiyadan (LOWEST_PRECEDENCE) kənarda işləyir. Beləliklə @CacheEvict commit-dən sonra
// icra olunur, keşdə tapılan məlumat üçün isə tranzaksiya ümumiyyətlə açılmır
@Configuration
@EnableCaching(order = Ordered.LOWEST_PRECEDENCE - 1)
public class CacheConfig implements CachingConfigurer {

    private static final String KEY_PREFIX = "fleettrack:";
    private static final int SCAN_BATCH_SIZE = 100;

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory, CacheProperties properties) {
        RedisCacheWriter cacheWriter = RedisCacheWriter.create(connectionFactory, writer -> writer
                // Sinxron yazı: təmizləmə cavabdan əvvəl bitir və xətalar errorHandler-ə çatır
                .immediateWrites()
                // Bütün keş təmizlənəndə Redis-i bloklayan KEYS əvəzinə SCAN istifadə olunur
                .batchStrategy(BatchStrategies.scan(SCAN_BATCH_SIZE)));

        return RedisCacheManager.builder(cacheWriter)
                .withCacheConfiguration(CacheNames.VEHICLES, cacheConfiguration(VehicleResponse.class, properties.vehiclesTtl()))
                .withCacheConfiguration(CacheNames.DRIVERS, cacheConfiguration(DriverResponse.class, properties.driversTtl()))
                .withCacheConfiguration(CacheNames.LAST_LOCATIONS, cacheConfiguration(VehicleLocationResponse.class, properties.lastLocationsTtl()))
                // Konfiqurasiyası olmayan keş adı TTL-siz yaranmasın, xəta versin
                .disableCreateOnMissingCache()
                .build();
    }

    // Redis əlçatmaz olsa və ya keşdəki JSON oxunmasa sorğu dayanmır: xəta log-a yazılır, məlumat bazadan oxunur
    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }

    // Hər keşin öz tipi var, ona görə JSON-a class adı yazılmır. Açar nümunəsi: fleettrack:vehicles::5
    private <T> RedisCacheConfiguration cacheConfiguration(Class<T> valueType, Duration ttl) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .prefixCacheNameWith(KEY_PREFIX)
                .entryTtl(ttl)
                .disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(new JacksonJsonRedisSerializer<>(valueType)));
    }
}
