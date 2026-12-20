package com.devlab.fleettrack.security;

import com.devlab.fleettrack.config.properties.JwtProperties;
import com.devlab.fleettrack.entity.User;
import com.devlab.fleettrack.entity.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private static final String ISSUER = "fleettrack";
    private static final String ROLE_CLAIM = "role";

    private final SecretKey signingKey;
    private final long expirationSeconds;

    public JwtService(JwtProperties properties) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
        this.expirationSeconds = properties.expirationSeconds();
    }

    public String generateToken(User user) {
        return generateToken(user.getEmail(), user.getRole());
    }

    // Login zamanı istifadəçi artıq UserPrincipal kimi yüklənib — bazaya təkrar müraciət etməmək üçün
    public String generateToken(UserPrincipal principal) {
        return generateToken(principal.getUsername(), principal.getRole());
    }

    private String generateToken(String email, Role role) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expirationSeconds);

        return Jwts.builder()
                .issuer(ISSUER)
                .subject(email)
                .claim(ROLE_CLAIM, role.name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
    }

    public JwtPayload parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(ISSUER)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return new JwtPayload(
                claims.getSubject(),
                parseRole(claims.get(ROLE_CLAIM, String.class)),
                claims.getExpiration().toInstant()
        );
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    private Role parseRole(String value) {
        if (value == null) {
            throw new MalformedJwtException("Missing role claim");
        }
        try {
            return Role.valueOf(value);
        } catch (IllegalArgumentException ex) {
            throw new MalformedJwtException("Unknown role claim: " + value, ex);
        }
    }
}
