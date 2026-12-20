package com.devlab.fleettrack.controller;

import com.devlab.fleettrack.dto.request.LoginRequest;
import com.devlab.fleettrack.dto.response.LoginResponse;
import com.devlab.fleettrack.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Obtain JWT access tokens")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // @SecurityRequirements() boşdur: Swagger-də bu endpoint üçün token tələb olunmadığını göstərir
    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Log in with email and password")
    @ApiResponse(responseCode = "200", description = "Authenticated, access token returned")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "401", description = "Invalid email or password, or account disabled")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
