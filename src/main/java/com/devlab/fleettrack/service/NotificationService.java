package com.devlab.fleettrack.service;

import com.devlab.fleettrack.dto.response.NotificationResponse;
import com.devlab.fleettrack.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    PageResponse<NotificationResponse> findAll(Pageable pageable);
}
