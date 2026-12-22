package com.devlab.fleettrack.controller;

import com.devlab.fleettrack.dto.request.AssignDriverRequest;
import com.devlab.fleettrack.dto.request.CreateVehicleRequest;
import com.devlab.fleettrack.dto.request.UpdateVehicleRequest;
import com.devlab.fleettrack.dto.request.UpdateVehicleStatusRequest;
import com.devlab.fleettrack.dto.request.VehicleFilter;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.dto.response.VehicleResponse;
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
@RequestMapping("/api/v1/vehicles")
@PreAuthorize("hasAnyRole('ADMIN', 'FLEET_MANAGER')")
@Tag(name = "Vehicles", description = "Vehicle management")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    @Operation(summary = "Create a new vehicle")
    @ApiResponse(responseCode = "201", description = "Vehicle created")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "409", description = "VIN or license plate is already in use")
    @ApiResponse(responseCode = "422", description = "Model year is out of range")
    public ResponseEntity<VehicleResponse> create(@Valid @RequestBody CreateVehicleRequest request) {
        VehicleResponse created = vehicleService.create(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    // Nümunə: ?status=AVAILABLE&make=toyota&modelYearFrom=2018&unassigned=true&sort=modelYear,desc&page=0&size=20
    @GetMapping
    @Operation(summary = "List vehicles with optional filters (paginated)")
    @ApiResponse(responseCode = "200", description = "Page of vehicles")
    @ApiResponse(responseCode = "400", description = "Invalid filter value, model year range or sort property")
    public PageResponse<VehicleResponse> findAll(
            @ParameterObject @Valid VehicleFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return vehicleService.findAll(filter, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a vehicle by id")
    @ApiResponse(responseCode = "200", description = "Vehicle found")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    public VehicleResponse findById(@PathVariable Long id) {
        return vehicleService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a vehicle (full update, status and driver excluded)")
    @ApiResponse(responseCode = "200", description = "Vehicle updated")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "409", description = "VIN or license plate is already in use, or the vehicle was modified concurrently")
    @ApiResponse(responseCode = "422", description = "Model year is out of range or mileage was decreased")
    public VehicleResponse update(@PathVariable Long id, @Valid @RequestBody UpdateVehicleRequest request) {
        return vehicleService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Change vehicle status (IN_USE is set only by driver assignment)")
    @ApiResponse(responseCode = "200", description = "Status changed")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "422", description = "Status IN_USE requested, vehicle has an assigned driver or maintenance in progress")
    public VehicleResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateVehicleStatusRequest request) {
        return vehicleService.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a vehicle (ADMIN only)")
    @ApiResponse(responseCode = "204", description = "Vehicle deleted")
    @ApiResponse(responseCode = "403", description = "Only ADMIN can delete vehicles")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "422", description = "Vehicle has an assigned driver or maintenance history")
    public void delete(@PathVariable Long id) {
        vehicleService.delete(id);
    }

    @PutMapping("/{id}/driver")
    @Operation(summary = "Assign a driver to a vehicle (replaces the current driver, if any)")
    @ApiResponse(responseCode = "200", description = "Driver assigned, vehicle status is IN_USE")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "404", description = "Vehicle or driver not found")
    @ApiResponse(responseCode = "409", description = "Vehicle was modified concurrently")
    @ApiResponse(responseCode = "422", description = "Driver is not ACTIVE or vehicle status does not allow assignment")
    public VehicleResponse assignDriver(@PathVariable Long id, @Valid @RequestBody AssignDriverRequest request) {
        return vehicleService.assignDriver(id, request);
    }

    @DeleteMapping("/{id}/driver")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Unassign the driver from a vehicle (no-op if there is none)")
    @ApiResponse(responseCode = "204", description = "Driver unassigned, vehicle status is AVAILABLE")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    @ApiResponse(responseCode = "409", description = "Vehicle was modified concurrently")
    public void unassignDriver(@PathVariable Long id) {
        vehicleService.unassignDriver(id);
    }
}
