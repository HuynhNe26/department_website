package com.huynhne.department.backend.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.huynhne.department.backend.domain.PaymentReceipt;

public interface PaymentReceiptRepository extends JpaRepository<PaymentReceipt, UUID> {

    List<PaymentReceipt> findTop12ByUserIdOrderByBillingMonthDesc(UUID userId);

    List<PaymentReceipt> findByBillingMonthOrderByCreatedAtDesc(LocalDate billingMonth);
}
