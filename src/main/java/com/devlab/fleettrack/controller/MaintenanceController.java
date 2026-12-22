package com.devlab.fleettrack.controller;

import com.devlab.fleettrack.dto.request.CompleteMaintenanceRequest;
import com.devlab.fleettrack.dto.request.CreateMaintenanceRequest;
import com.devlab.fleettrack.dto.request.MaintenanceFilter;
import com.devlab.fleettrack.dto.request.UpdateMaintenanceRequest;
import com.devlab.fleettrack.dto.response.MaintenanceResponse;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.service.MaintenanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

// Xidmət qeydləri yalnız maşının altında idarə olunur
@RestController
@RequestMapping("/api/v1/vehicles/{vehicleId}/maintenance-records")
@PreAuthorize("hasAnyRole('ADMIN', 'FLEET_MANAGER')")
@Tag(name = "Maintenance", description = "Vehicle maintenance history")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @PostMapping
    @Operation(summary = "Create a maintenance record (SCHEDULED, or COMPLETED for a past service)")
    @ApiResponse(responseCode = "201", description = "Maintenance record created")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "422", description = "Vehicle is RETIRED, status is not allowed, or date/mileage rules are violated")
    public ResponseEntity<MaintenanceResponse> create(@PathVariable Long vehicleId,
                                                      @Valid @RequestBody CreateMaintenanceRequest request) {
        MaintenanceResponse created = maintenanceService.create(vehicleId, request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    // Nümunə: ?type=OIL_CHANGE&status=COMPLETED&serviceDateFrom=2026-01-01&serviceDateTo=2026-12-31&sort=cost,desc&page=0&size=20
    @GetMapping
    @Operation(summary = "List maintenance records of a vehicle with optional filters (paginated)")
    @ApiResponse(responseCode = "200", description = "Page of maintenance records")
    @ApiResponse(responseCode = "400", description = "Invalid filter value, service date range or sort property")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    public PageResponse<MaintenanceResponse> findAll(
            @PathVariable Long vehicleId,
            @ParameterObject @Valid MaintenanceFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "serviceDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return maintenanceService.findAll(vehicleId, filter, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a maintenance record by id")
    @ApiResponse(responseCode = "200", description = "Maintenance record found")
    @ApiResponse(responseCode = "404", description = "Vehicle or maintenance record not found")
    public MaintenanceResponse findById(@PathVariable Long vehicleId, @PathVariable Long id) {
        return maintenanceService.findById(vehicleId, id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a maintenance record (full update, status excluded)")
    @ApiResponse(responseCode = "200", description = "Maintenance record updated")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "404", description = "Vehicle or maintenance record not found")
    @ApiResponse(responseCode = "422", description = "Date/mileage rules are violated")
    public MaintenanceResponse update(@PathVariable Long vehicleId, @PathVariable Long id,
                                      @Valid @RequestBody UpdateMaintenanceRequest request) {
        return maintenanceService.update(vehicleId, id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a maintenance record (ADMIN only)")
    @ApiResponse(responseCode = "204", description = "Maintenance record deleted")
    @ApiResponse(responseCode = "403", description = "Only ADMIN can delete maintenance records")
    @ApiResponse(responseCode = "404", description = "Vehicle or maintenance record not found")
    @ApiResponse(responseCode = "422", description = "Maintenance is in progress")
    public void delete(@PathVariable Long vehicleId, @PathVariable Long id) {
        maintenanceService.delete(vehicleId, id);
    }

    @PatchMapping("/{id}/start")
    @Operation(summary = "Start maintenance (SCHEDULED / OVERDUE → IN_PROGRESS); vehicle becomes IN_MAINTENANCE")
    @ApiResponse(responseCode = "200", description = "Maintenance started")
    @ApiResponse(responseCode = "404", description = "Vehicle or maintenance record not found")
    @ApiResponse(responseCode = "409", description = "Vehicle was modified concurrently")
    @ApiResponse(responseCode = "422", description = "Status does not allow starting, vehicle has an assigned driver or is RETIRED")
    public MaintenanceResponse start(@PathVariable Long vehicleId, @PathVariable Long id) {
        return maintenanceService.start(vehicleId, id);
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Complete maintenance (IN_PROGRESS → COMPLETED); vehicle becomes AVAILABLE if no other maintenance is in progress")
    @ApiResponse(responseCode = "200", description = "Maintenance completed")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "404", description = "Vehicle or maintenance record not found")
    @ApiResponse(responseCode = "409", description = "Vehicle was modified concurrently")
    @ApiResponse(responseCode = "422", description = "Maintenance is not IN_PROGRESS, or date/mileage rules are violated")
    public MaintenanceResponse complete(@PathVariable Long vehicleId, @PathVariable Long id,
                                        @Valid @RequestBody CompleteMaintenanceRequest request) {
        return maintenanceService.complete(vehicleId, id, request);
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel maintenance (SCHEDULED / OVERDUE → CANCELLED)")
    @ApiResponse(responseCode = "200", description = "Maintenance cancelled")
    @ApiResponse(responseCode = "404", description = "Vehicle or maintenance record not found")
    @ApiResponse(responseCode = "422", description = "Status does not allow cancelling")
    public MaintenanceResponse cancel(@PathVariable Long vehicleId, @PathVariable Long id) {
        return maintenanceService.cancel(vehicleId, id);
    }
}
