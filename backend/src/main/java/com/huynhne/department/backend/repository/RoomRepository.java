package com.huynhne.department.backend.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.huynhne.department.backend.domain.Room;

public interface RoomRepository extends JpaRepository<Room, UUID> {

    Optional<Room> findByCodeIgnoreCase(String code);
}
