package com.huynhne.department.backend.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.huynhne.department.backend.config.AppProperties;
import com.huynhne.department.backend.domain.RoleType;
import com.huynhne.department.backend.domain.User;
import com.huynhne.department.backend.exception.AppException;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;

import org.springframework.http.HttpStatus;

@Service
public class JwtService {

    private static final String TOKEN_TYPE = "tokenType";
    private static final String ROLE = "role";
    private static final String EMAIL = "email";
    private static final String TOKEN_ID = "tokenId";

    private final AppProperties.Jwt properties;
    private final SecretKey accessSecretKey;
    private final SecretKey refreshSecretKey;

    public JwtService(AppProperties appProperties) {
        this.properties = appProperties.getSecurity().getJwt();
        this.accessSecretKey = Keys.hmacShaKeyFor(properties.getAccessSecret().getBytes(StandardCharsets.UTF_8));
        this.refreshSecretKey = Keys.hmacShaKeyFor(properties.getRefreshSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plus(properties.getAccessTokenMinutes(), ChronoUnit.MINUTES);
        return Jwts.builder()
            .issuer(properties.getIssuer())
            .subject(user.getId().toString())
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiry))
            .claim(TOKEN_TYPE, "access")
            .claim(EMAIL, user.getEmail())
            .claim(ROLE, user.getRole().name())
            .signWith(accessSecretKey)
            .compact();
    }

    public String createRefreshToken(User user, String tokenId) {
        Instant now = Instant.now();
        Instant expiry = now.plus(properties.getRefreshTokenDays(), ChronoUnit.DAYS);
        return Jwts.builder()
            .issuer(properties.getIssuer())
            .subject(user.getId().toString())
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiry))
            .claim(TOKEN_TYPE, "refresh")
            .claim(TOKEN_ID, tokenId)
            .signWith(refreshSecretKey)
            .compact();
    }

    public Optional<AuthenticatedUser> parseAccessUser(String token) {
        Claims claims = parse(token, accessSecretKey);
        if (!"access".equals(claims.get(TOKEN_TYPE, String.class))) {
            return Optional.empty();
        }
        return Optional.of(new AuthenticatedUser(
            UUID.fromString(claims.getSubject()),
            claims.get(EMAIL, String.class),
            RoleType.valueOf(claims.get(ROLE, String.class))
        ));
    }

    public RefreshPayload parseRefreshToken(String token) {
        Claims claims = parse(token, refreshSecretKey);
        if (!"refresh".equals(claims.get(TOKEN_TYPE, String.class))) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }
        return new RefreshPayload(
            UUID.fromString(claims.getSubject()),
            claims.get(TOKEN_ID, String.class),
            claims.getExpiration().toInstant()
        );
    }

    private Claims parse(String token, SecretKey key) {
        try {
            return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        } catch (JwtException | IllegalArgumentException exception) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }
    }

    public record RefreshPayload(UUID userId, String tokenId, Instant expiresAt) {
    }
}
