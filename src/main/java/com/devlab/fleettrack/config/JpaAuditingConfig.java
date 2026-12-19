package com.devlab.fleettrack.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

// @CreatedDate və @LastModifiedDate sahələrinin avtomatik doldurulmasını aktivləşdirir
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
