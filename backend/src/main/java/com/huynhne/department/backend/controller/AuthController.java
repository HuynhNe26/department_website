package com.huynhne.department.backend.controller;

import java.util.Arrays;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.huynhne.department.backend.dto.auth.AuthDtos;
import com.huynhne.department.backend.security.CookieService;
import com.huynhne.department.backend.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CookieService cookieService;

    public AuthController(AuthService authService, CookieService cookieService) {
        this.authService = authService;
        this.cookieService = cookieService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthDtos.AuthResponse> register(@Valid @RequestBody AuthDtos.RegisterRequest request) {
        return withCookies(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthDtos.AuthResponse> login(
        @Valid @RequestBody AuthDtos.LoginRequest request,
        HttpServletRequest httpServletRequest,
        @RequestHeader(value = "User-Agent", required = false) String userAgent
    ) {
        String ipAddress = extractIp(httpServletRequest);
        return withCookies(authService.login(request, ipAddress, userAgent));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthDtos.AuthResponse> refresh(
        @CookieValue(name = "dept_refresh_token", required = false) String refreshToken
    ) {
        return withCookies(authService.refresh(refreshToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
        @CookieValue(name = "dept_refresh_token", required = false) String refreshToken
    ) {
        authService.logout(refreshToken);
        return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, cookieService.clearAccessCookie().toString())
            .header(HttpHeaders.SET_COOKIE, cookieService.clearRefreshCookie().toString())
            .body(java.util.Map.of("message", "Đăng xuất thành công"));
    }

    private ResponseEntity<AuthDtos.AuthResponse> withCookies(AuthService.AuthResult authResult) {
        return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, authResult.accessToken() == null ? cookieService.clearAccessCookie().toString() : cookieService.accessCookie(authResult.accessToken()).toString())
            .header(HttpHeaders.SET_COOKIE, authResult.refreshToken() == null ? cookieService.clearRefreshCookie().toString() : cookieService.refreshCookie(authResult.refreshToken()).toString())
            .body(authResult.response());
    }

    private String extractIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return Arrays.stream(forwarded.split(",")).findFirst().orElse(forwarded).trim();
        }
        return request.getRemoteAddr();
    }
}
