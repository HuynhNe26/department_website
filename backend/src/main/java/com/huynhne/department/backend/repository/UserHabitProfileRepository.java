package com.huynhne.department.backend.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.huynhne.department.backend.domain.UserHabitProfile;

public interface UserHabitProfileRepository extends JpaRepository<UserHabitProfile, UUID> {

    Optional<UserHabitProfile> findByUserId(UUID userId);
}
