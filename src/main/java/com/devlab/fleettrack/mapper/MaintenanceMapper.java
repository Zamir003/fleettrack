package com.devlab.fleettrack.mapper;

import com.devlab.fleettrack.dto.request.CreateMaintenanceRequest;
import com.devlab.fleettrack.dto.request.UpdateMaintenanceRequest;
import com.devlab.fleettrack.dto.response.MaintenanceResponse;
import com.devlab.fleettrack.entity.MaintenanceRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface MaintenanceMapper {

    // Maşın və status servisdə təyin olunur
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    MaintenanceRecord toEntity(CreateMaintenanceRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(UpdateMaintenanceRequest request, @MappingTarget MaintenanceRecord record);

    // LAZY proxy-də getId() maşını bazadan yükləmir
    @Mapping(target = "vehicleId", source = "vehicle.id")
    MaintenanceResponse toResponse(MaintenanceRecord record);
}
