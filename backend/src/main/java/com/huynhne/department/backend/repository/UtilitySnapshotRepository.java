package com.huynhne.department.backend.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.huynhne.department.backend.domain.UtilitySnapshot;

public interface UtilitySnapshotRepository extends JpaRepository<UtilitySnapshot, UUID> {

    Optional<UtilitySnapshot> findByUserIdAndBillingMonth(UUID userId, LocalDate billingMonth);

    List<UtilitySnapshot> findTop12ByUserIdOrderByBillingMonthDesc(UUID userId);

    List<UtilitySnapshot> findByBillingMonthOrderByCreatedAtDesc(LocalDate billingMonth);
}
