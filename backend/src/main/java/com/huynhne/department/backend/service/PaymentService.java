package com.huynhne.department.backend.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.huynhne.department.backend.domain.PaymentStatus;
import com.huynhne.department.backend.domain.User;
import com.huynhne.department.backend.dto.admin.AdminDtos;
import com.huynhne.department.backend.dto.portal.PortalDtos;
import com.huynhne.department.backend.exception.AppException;
import com.huynhne.department.backend.mapper.ResponseMapper;
import com.huynhne.department.backend.repository.PaymentReceiptRepository;

@Service
public class PaymentService {

    private final PaymentReceiptRepository paymentReceiptRepository;
    private final CloudinaryService cloudinaryService;

    public PaymentService(PaymentReceiptRepository paymentReceiptRepository, CloudinaryService cloudinaryService) {
        this.paymentReceiptRepository = paymentReceiptRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @Transactional(readOnly = true)
    public List<PortalDtos.PaymentReceiptResponse> myPayments(UUID userId) {
        return paymentReceiptRepository.findTop12ByUserIdOrderByBillingMonthDesc(userId).stream()
            .map(ResponseMapper::toPaymentSummary)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PortalDtos.PaymentReceiptResponse> byMonth(LocalDate month) {
        return paymentReceiptRepository.findByBillingMonthOrderByCreatedAtDesc(month.withDayOfMonth(1)).stream()
            .map(ResponseMapper::toPaymentSummary)
            .toList();
    }

    @Transactional
    public PortalDtos.PaymentReceiptResponse submitTenantProof(UUID paymentId, User currentUser, AdminDtos.PaymentProofRequest request) {
        var receipt = paymentReceiptRepository.findById(paymentId)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu thu"));
        if (!receipt.getUser().getId().equals(currentUser.getId())) {
            throw new AppException(HttpStatus.FORBIDDEN, "Bạn không thể cập nhật phiếu thu này");
        }
        var upload = cloudinaryService.upload(request.getTenantReceiptImage(), "payments/tenant/" + receipt.getBillingMonth());
        if (upload != null) {
            receipt.setTenantReceiptImageUrl(upload.secureUrl());
        }
        receipt.setNote(request.getNote());
        receipt.setStatus(PaymentStatus.PENDING);
        return ResponseMapper.toPaymentSummary(paymentReceiptRepository.save(receipt));
    }

    @Transactional
    public PortalDtos.PaymentReceiptResponse confirmPayment(UUID paymentId, User adminUser, AdminDtos.PaymentConfirmationRequest request) {
        var receipt = paymentReceiptRepository.findById(paymentId)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu thu"));
        var upload = cloudinaryService.upload(request.getAdminConfirmationImage(), "payments/admin/" + receipt.getBillingMonth());
        if (upload != null) {
            receipt.setAdminConfirmationImageUrl(upload.secureUrl());
        }
        receipt.setAmount(request.getAmount());
        receipt.setNote(request.getNote());
        receipt.setStatus(PaymentStatus.CONFIRMED);
        receipt.setConfirmedAt(Instant.now());
        receipt.setConfirmedBy(adminUser);
        return ResponseMapper.toPaymentSummary(paymentReceiptRepository.save(receipt));
    }
}
