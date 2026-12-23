package com.devlab.fleettrack.controller;

import com.devlab.fleettrack.dto.response.NotificationResponse;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Yalnız oxumaq olur: bildirişləri sistem özü yaradır (NotificationListener)
@RestController
@RequestMapping("/api/v1/notifications")
@PreAuthorize("hasAnyRole('ADMIN', 'FLEET_MANAGER')")
@Tag(name = "Notifications", description = "Maintenance and vehicle offline alerts")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @Operation(summary = "List notifications, newest first (paginated)")
    @ApiResponse(responseCode = "200", description = "Page of notifications")
    @ApiResponse(responseCode = "400", description = "Invalid sort property")
    public PageResponse<NotificationResponse> findAll(
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return notificationService.findAll(pageable);
    }
}
