package com.devlab.fleettrack.websocket;

import com.devlab.fleettrack.security.JwtPayload;
import com.devlab.fleettrack.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class StompAuthInterceptor implements ChannelInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public StompAuthInterceptor(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            return message;
        }

        SimpMessageType type = accessor.getMessageType();
        if (type == SimpMessageType.CONNECT) {
            accessor.setUser(authenticate(accessor.getFirstNativeHeader(HttpHeaders.AUTHORIZATION)));
        } else if (type == SimpMessageType.SUBSCRIBE && accessor.getUser() == null) {
            throw new MessageDeliveryException("Authentication is required");
        } else if (type == SimpMessageType.MESSAGE) {
            // Client-in SEND mesajı: kanallara yalnız server yazır, yoxsa saxta bildiriş göndərmək olardı
            throw new MessageDeliveryException("Sending messages is not allowed");
        }
        return message;
    }

    private Authentication authenticate(String header) {
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            throw new MessageDeliveryException("Token is missing");
        }
        try {
            JwtPayload payload = jwtService.parseToken(header.substring(BEARER_PREFIX.length()).trim());
            UserDetails user = userDetailsService.loadUserByUsername(payload.email());
            if (!user.isEnabled()) {
                throw new MessageDeliveryException("User account is disabled");
            }
            return UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities());
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
            throw new MessageDeliveryException("Invalid or expired token");
        }
    }
}
