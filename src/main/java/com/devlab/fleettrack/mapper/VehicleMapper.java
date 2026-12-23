package com.devlab.fleettrack.mapper;

import com.devlab.fleettrack.dto.request.CreateVehicleRequest;
import com.devlab.fleettrack.dto.request.UpdateVehicleRequest;
import com.devlab.fleettrack.dto.response.DriverSummaryResponse;
import com.devlab.fleettrack.dto.response.VehicleResponse;
import com.devlab.fleettrack.entity.Driver;
import com.devlab.fleettrack.entity.Vehicle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface VehicleMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "assignedDriver", ignore = true)
    @Mapping(target = "lastSeenAt", ignore = true)
    @Mapping(target = "offline", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Vehicle toEntity(CreateVehicleRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "assignedDriver", ignore = true)
    @Mapping(target = "lastSeenAt", ignore = true)
    @Mapping(target = "offline", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(UpdateVehicleRequest request, @MappingTarget Vehicle vehicle);

    VehicleResponse toResponse(Vehicle vehicle);

    // toResponse içində assignedDriver üçün avtomatik istifadə olunur (null → null)
    DriverSummaryResponse toDriverSummary(Driver driver);
}
