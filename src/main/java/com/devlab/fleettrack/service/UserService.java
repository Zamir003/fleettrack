package com.devlab.fleettrack.service;

import com.devlab.fleettrack.dto.request.CreateUserRequest;
import com.devlab.fleettrack.dto.response.PageResponse;
import com.devlab.fleettrack.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse create(CreateUserRequest request);

    PageResponse<UserResponse> findAll(Pageable pageable);

    UserResponse findById(Long id);
}
