package com.devlab.fleettrack.controller;

import com.devlab.fleettrack.dto.request.CreateDriverRequest;
import com.devlab.fleettrack.dto.request.DriverFilter;
import com.devlab.fleettrack.dto.request.UpdateDriverRequest;
import com.devlab.fleettrack.dto.request.UpdateDriverStatusRequest;
import com.devlab.fleettrack.dto.response.DriverResponse;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.dto.response.VehicleResponse;
import com.devlab.fleettrack.service.DriverService;
import com.devlab.fleettrack.service.VehicleService;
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

@RestController
@RequestMapping("/api/v1/drivers")
@PreAuthorize("hasAnyRole('ADMIN', 'FLEET_MANAGER')")
@Tag(name = "Drivers", description = "Driver management")
public class DriverController {

    private final DriverService driverService;
    private final VehicleService vehicleService;

    public DriverController(DriverService driverService, VehicleService vehicleService) {
        this.driverService = driverService;
        this.vehicleService = vehicleService;
    }

    @PostMapping
    @Operation(summary = "Create a new driver")
    @ApiResponse(responseCode = "201", description = "Driver created")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "409", description = "Email or license number is already in use")
    @ApiResponse(responseCode = "422", description = "Driver is younger than 18")
    public ResponseEntity<DriverResponse> create(@Valid @RequestBody CreateDriverRequest request) {
        DriverResponse created = driverService.create(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    // Nümunə: ?status=ACTIVE&licenseCategory=B&search=mammadov&sort=lastName,asc&page=0&size=20
    @GetMapping
    @Operation(summary = "List drivers with optional filters (paginated)")
    @ApiResponse(responseCode = "200", description = "Page of drivers")
    @ApiResponse(responseCode = "400", description = "Invalid filter value or sort property")
    public PageResponse<DriverResponse> findAll(
            @ParameterObject @Valid DriverFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return driverService.findAll(filter, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a driver by id")
    @ApiResponse(responseCode = "200", description = "Driver found")
    @ApiResponse(responseCode = "404", description = "Driver not found")
    public DriverResponse findById(@PathVariable Long id) {
        return driverService.findById(id);
    }

    // Sürücü profilindəki maşınlar. Nümunə: ?sort=licensePlate,asc&page=0&size=20
    @GetMapping("/{id}/vehicles")
    @Operation(summary = "List vehicles assigned to a driver (paginated)")
    @ApiResponse(responseCode = "200", description = "Page of the driver's vehicles")
    @ApiResponse(responseCode = "400", description = "Invalid sort property")
    @ApiResponse(responseCode = "404", description = "Driver not found")
    public PageResponse<VehicleResponse> findVehicles(
            @PathVariable Long id,
            @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return vehicleService.findByDriver(id, pageable);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a driver (full update, status excluded)")
    @ApiResponse(responseCode = "200", description = "Driver updated")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "404", description = "Driver not found")
    @ApiResponse(responseCode = "409", description = "Email or license number is already in use")
    @ApiResponse(responseCode = "422", description = "Driver is younger than 18")
    public DriverResponse update(@PathVariable Long id, @Valid @RequestBody UpdateDriverRequest request) {
        return driverService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Change driver status")
    @ApiResponse(responseCode = "200", description = "Status changed")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "404", description = "Driver not found")
    @ApiResponse(responseCode = "422", description = "Driver with assigned vehicles cannot be made INACTIVE")
    public DriverResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateDriverStatusRequest request) {
        return driverService.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a driver (ADMIN only)")
    @ApiResponse(responseCode = "204", description = "Driver deleted")
    @ApiResponse(responseCode = "403", description = "Only ADMIN can delete drivers")
    @ApiResponse(responseCode = "404", description = "Driver not found")
    @ApiResponse(responseCode = "422", description = "Driver has assigned vehicles")
    public void delete(@PathVariable Long id) {
        driverService.delete(id);
    }
}
