package com.huynhne.department.backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.huynhne.department.backend.domain.IncidentReport;

public interface IncidentReportRepository extends JpaRepository<IncidentReport, UUID> {

    List<IncidentReport> findTop20ByUserIdOrderByCreatedAtDesc(UUID userId);

    List<IncidentReport> findTop50ByOrderByCreatedAtDesc();
}
