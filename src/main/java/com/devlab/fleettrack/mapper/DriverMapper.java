package com.devlab.fleettrack.mapper;

import com.devlab.fleettrack.dto.request.CreateDriverRequest;
import com.devlab.fleettrack.dto.request.UpdateDriverRequest;
import com.devlab.fleettrack.dto.response.DriverResponse;
import com.devlab.fleettrack.entity.Driver;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface DriverMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Driver toEntity(CreateDriverRequest request);

    // Mövcud entity-nin sahələrini yeniləyir (yeni obyekt yaratmır)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(UpdateDriverRequest request, @MappingTarget Driver driver);

    DriverResponse toResponse(Driver driver);
}
