package com.devlab.fleettrack.repository;

import com.devlab.fleettrack.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
