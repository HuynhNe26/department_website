package com.huynhne.department.backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.huynhne.department.backend.domain.LoginAudit;

public interface LoginAuditRepository extends JpaRepository<LoginAudit, UUID> {

    List<LoginAudit> findTop20ByOrderByLoggedInAtDesc();
}
