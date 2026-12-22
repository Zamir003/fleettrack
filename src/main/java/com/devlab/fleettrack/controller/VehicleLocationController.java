package com.devlab.fleettrack.controller;

import com.devlab.fleettrack.dto.request.LocationFilter;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.dto.response.VehicleLocationResponse;
import com.devlab.fleettrack.service.VehicleLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/vehicles/{vehicleId}/locations")
@PreAuthorize("hasAnyRole('ADMIN', 'FLEET_MANAGER')")
@Tag(name = "Vehicle locations", description = "Vehicle location history")
public class VehicleLocationController {

    private final VehicleLocationService vehicleLocationService;

    public VehicleLocationController(VehicleLocationService vehicleLocationService) {
        this.vehicleLocationService = vehicleLocationService;
    }

    // Nümunə: ?from=2026-12-23T06:00:00Z&to=2026-12-23T08:00:00Z&page=0&size=20
    @GetMapping
    @Operation(summary = "List locations of a vehicle in a time range, newest first (paginated)")
    @ApiResponse(responseCode = "200", description = "Page of locations")
    @ApiResponse(responseCode = "400", description = "Invalid time range or sort property")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    public PageResponse<VehicleLocationResponse> findHistory(
            @PathVariable Long vehicleId,
            @ParameterObject @Valid LocationFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "recordedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return vehicleLocationService.findHistory(vehicleId, filter, pageable);
    }

    @GetMapping("/latest")
    @Operation(summary = "Get the last known location of a vehicle")
    @ApiResponse(responseCode = "200", description = "Last known location")
    @ApiResponse(responseCode = "404", description = "Vehicle not found or it has no locations yet")
    public VehicleLocationResponse findLatest(@PathVariable Long vehicleId) {
        return vehicleLocationService.findLatest(vehicleId);
    }
}
