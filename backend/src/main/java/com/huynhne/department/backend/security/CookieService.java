package com.huynhne.department.backend.security;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import com.huynhne.department.backend.config.AppProperties;

@Service
public class CookieService {

    private final AppProperties.Jwt jwtProperties;

    public CookieService(AppProperties properties) {
        this.jwtProperties = properties.getSecurity().getJwt();
    }

    public ResponseCookie accessCookie(String value) {
        return ResponseCookie.from(jwtProperties.getAccessCookieName(), value)
            .httpOnly(true)
            .secure(jwtProperties.isSecureCookie())
            .sameSite("Lax")
            .path("/")
            .maxAge(jwtProperties.getAccessTokenMinutes() * 60)
            .build();
    }

    public ResponseCookie refreshCookie(String value) {
        return ResponseCookie.from(jwtProperties.getRefreshCookieName(), value)
            .httpOnly(true)
            .secure(jwtProperties.isSecureCookie())
            .sameSite("Strict")
            .path("/api/auth")
            .maxAge(jwtProperties.getRefreshTokenDays() * 24 * 60 * 60)
            .build();
    }

    public ResponseCookie clearAccessCookie() {
        return ResponseCookie.from(jwtProperties.getAccessCookieName(), "")
            .httpOnly(true)
            .secure(jwtProperties.isSecureCookie())
            .sameSite("Lax")
            .path("/")
            .maxAge(0)
            .build();
    }

    public ResponseCookie clearRefreshCookie() {
        return ResponseCookie.from(jwtProperties.getRefreshCookieName(), "")
            .httpOnly(true)
            .secure(jwtProperties.isSecureCookie())
            .sameSite("Strict")
            .path("/api/auth")
            .maxAge(0)
            .build();
    }

    public String getAccessCookieName() {
        return jwtProperties.getAccessCookieName();
    }

    public String getRefreshCookieName() {
        return jwtProperties.getRefreshCookieName();
    }
}
