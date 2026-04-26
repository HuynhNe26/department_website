package com.huynhne.department.backend.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.huynhne.department.backend.config.AppProperties;
import com.huynhne.department.backend.domain.ChatConversation;
import com.huynhne.department.backend.domain.RefreshToken;
import com.huynhne.department.backend.domain.RoleType;
import com.huynhne.department.backend.domain.User;
import com.huynhne.department.backend.domain.UserHabitProfile;
import com.huynhne.department.backend.domain.UserStatus;
import com.huynhne.department.backend.dto.auth.AuthDtos;
import com.huynhne.department.backend.exception.AppException;
import com.huynhne.department.backend.mapper.ResponseMapper;
import com.huynhne.department.backend.repository.ChatConversationRepository;
import com.huynhne.department.backend.repository.LoginAuditRepository;
import com.huynhne.department.backend.repository.RefreshTokenRepository;
import com.huynhne.department.backend.repository.UserHabitProfileRepository;
import com.huynhne.department.backend.repository.UserRepository;
import com.huynhne.department.backend.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final LoginAuditRepository loginAuditRepository;
    private final ChatConversationRepository chatConversationRepository;
    private final UserHabitProfileRepository habitProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AppProperties properties;

    public AuthService(
        UserRepository userRepository,
        RefreshTokenRepository refreshTokenRepository,
        LoginAuditRepository loginAuditRepository,
        ChatConversationRepository chatConversationRepository,
        UserHabitProfileRepository habitProfileRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        AppProperties properties
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.loginAuditRepository = loginAuditRepository;
        this.chatConversationRepository = chatConversationRepository;
        this.habitProfileRepository = habitProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.properties = properties;
    }

    @Transactional
    public AuthResult register(AuthDtos.RegisterRequest request) {
        userRepository.findByEmailIgnoreCase(request.email()).ifPresent(existing -> {
            throw new AppException(HttpStatus.CONFLICT, "Email đã tồn tại");
        });

        User user = User.builder()
            .fullName(request.fullName())
            .email(request.email().toLowerCase())
            .passwordHash(passwordEncoder.encode(request.password()))
            .phone(request.phone())
            .role(RoleType.TENANT)
            .status(UserStatus.ACTIVE)
            .failedLoginAttempts(0)
            .build();
        User savedUser = userRepository.save(user);
        chatConversationRepository.save(ChatConversation.builder()
            .tenant(savedUser)
            .topic("Ho tro quan tri vien")
            .active(true)
            .build());
        habitProfileRepository.save(UserHabitProfile.builder()
            .user(savedUser)
            .notes("Ho so thoi quen se duoc cap nhat sau cac ky su dung")
            .build());
        return issueTokens(savedUser, "Đăng ký thành công");
    }

    @Transactional
    public AuthResult login(AuthDtos.LoginRequest request, String ipAddress, String userAgent) {
        User user = userRepository.findByEmailIgnoreCase(request.email())
            .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "Sai email hoặc mật khẩu"));

        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            recordAudit(Optional.of(user), request.email(), false, ipAddress, userAgent, "Account is temporarily locked");
            throw new AppException(HttpStatus.LOCKED, "Tài khoản đang bị khóa tạm thời");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            int failedAttempts = Optional.ofNullable(user.getFailedLoginAttempts()).orElse(0) + 1;
            user.setFailedLoginAttempts(failedAttempts);
            if (failedAttempts >= properties.getSecurity().getLockout().getMaxAttempts()) {
                user.setLockedUntil(Instant.now().plus(properties.getSecurity().getLockout().getLockMinutes(), ChronoUnit.MINUTES));
                user.setStatus(UserStatus.LOCKED);
            }
            userRepository.save(user);
            recordAudit(Optional.of(user), request.email(), false, ipAddress, userAgent, "Invalid password");
            throw new AppException(HttpStatus.UNAUTHORIZED, "Sai email hoặc mật khẩu");
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setStatus(UserStatus.ACTIVE);
        user.setLastLoginAt(Instant.now());
        User savedUser = userRepository.save(user);
        recordAudit(Optional.of(savedUser), request.email(), true, ipAddress, userAgent, null);
        return issueTokens(savedUser, "Đăng nhập thành công");
    }

    @Transactional
    public AuthResult refresh(String refreshToken) {
        JwtService.RefreshPayload payload = jwtService.parseRefreshToken(refreshToken);
        RefreshToken existing = refreshTokenRepository.findByTokenId(payload.tokenId())
            .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "Refresh token không hợp lệ"));
        if (existing.getRevokedAt() != null || existing.getExpiresAt().isBefore(Instant.now())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Refresh token đã hết hạn hoặc bị thu hồi");
        }
        existing.setRevokedAt(Instant.now());
        refreshTokenRepository.save(existing);
        User user = existing.getUser();
        return issueTokens(user, "Phiên làm việc đã được gia hạn");
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        try {
            JwtService.RefreshPayload payload = jwtService.parseRefreshToken(refreshToken);
            refreshTokenRepository.findByTokenId(payload.tokenId()).ifPresent(token -> {
                token.setRevokedAt(Instant.now());
                refreshTokenRepository.save(token);
            });
        } catch (AppException ignored) {
            // Ignore invalid token on logout.
        }
    }

    private AuthResult issueTokens(User user, String message) {
        String tokenId = UUID.randomUUID().toString();
        RefreshToken refreshToken = RefreshToken.builder()
            .user(user)
            .tokenId(tokenId)
            .expiresAt(Instant.now().plus(properties.getSecurity().getJwt().getRefreshTokenDays(), ChronoUnit.DAYS))
            .build();
        refreshTokenRepository.save(refreshToken);
        return new AuthResult(
            jwtService.createAccessToken(user),
            jwtService.createRefreshToken(user, tokenId),
            new AuthDtos.AuthResponse(message, ResponseMapper.toSession(user))
        );
    }

    private void recordAudit(Optional<User> user, String email, boolean successful, String ipAddress, String userAgent, String failureReason) {
        loginAuditRepository.save(com.huynhne.department.backend.domain.LoginAudit.builder()
            .user(user.orElse(null))
            .email(email)
            .successful(successful)
            .ipAddress(ipAddress)
            .userAgent(userAgent)
            .failureReason(failureReason)
            .loggedInAt(Instant.now())
            .build());
    }

    public record AuthResult(String accessToken, String refreshToken, AuthDtos.AuthResponse response) {
    }
}
