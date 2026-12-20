package com.devlab.fleettrack.mapper;

import com.devlab.fleettrack.dto.response.UserResponse;
import com.devlab.fleettrack.entity.User;
import org.mapstruct.Mapper;

@Mapper
public interface UserMapper {

    UserResponse toResponse(User user);
}
