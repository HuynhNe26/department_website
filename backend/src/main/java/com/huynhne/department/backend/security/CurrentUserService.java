package com.huynhne.department.backend.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.huynhne.department.backend.domain.User;
import com.huynhne.department.backend.exception.AppException;
import com.huynhne.department.backend.repository.UserRepository;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthenticatedUser requireAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        return user;
    }

    public User requireCurrentUserEntity() {
        AuthenticatedUser user = requireAuthenticatedUser();
        return userRepository.findById(user.id())
            .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "User no longer exists"));
    }
}
