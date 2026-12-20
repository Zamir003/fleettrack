package com.devlab.fleettrack.service;

import com.devlab.fleettrack.dto.request.LoginRequest;
import com.devlab.fleettrack.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
