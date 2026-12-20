package com.devlab.fleettrack.service.impl;

import com.devlab.fleettrack.dto.request.LoginRequest;
import com.devlab.fleettrack.dto.response.LoginResponse;
import com.devlab.fleettrack.security.JwtService;
import com.devlab.fleettrack.security.UserPrincipal;
import com.devlab.fleettrack.service.AuthService;
import com.devlab.fleettrack.util.EmailUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        String email = EmailUtils.normalize(request.email());

        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        String token = jwtService.generateToken(principal);
        log.info("User logged in: {}", email);

        return LoginResponse.bearer(token, jwtService.getExpirationSeconds());
    }
}
