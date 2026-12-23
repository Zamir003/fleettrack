package com.devlab.fleettrack.service.impl;

import com.devlab.fleettrack.dto.response.NotificationResponse;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.repository.NotificationRepository;
import com.devlab.fleettrack.service.NotificationService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // Cavabda maşının yalnız id-si var, ona görə maşınlar üçün əlavə sorğu getmir
    @Override
    public PageResponse<NotificationResponse> findAll(Pageable pageable) {
        return PageResponse.from(notificationRepository.findAll(pageable)
                .map(NotificationResponse::from));
    }
}
