package com.huynhne.department.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.huynhne.department.backend.domain.Contract;
import com.huynhne.department.backend.domain.ContractStatus;

public interface ContractRepository extends JpaRepository<Contract, UUID> {

    Optional<Contract> findFirstByUserIdAndStatusOrderByEndDateDesc(UUID userId, ContractStatus status);

    List<Contract> findAllByStatusOrderByEndDateAsc(ContractStatus status);
}
