package com.huynhne.department.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.huynhne.department.backend.dto.admin.AdminDtos;
import com.huynhne.department.backend.dto.portal.PortalDtos;
import com.huynhne.department.backend.security.CurrentUserService;
import com.huynhne.department.backend.service.PaymentService;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final CurrentUserService currentUserService;

    public PaymentController(PaymentService paymentService, CurrentUserService currentUserService) {
        this.paymentService = paymentService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/me")
    public List<PortalDtos.PaymentReceiptResponse> myPayments() {
        return paymentService.myPayments(currentUserService.requireCurrentUserEntity().getId());
    }

    @PostMapping("/{paymentId}/proof")
    public PortalDtos.PaymentReceiptResponse submitProof(
        @PathVariable UUID paymentId,
        @Valid @ModelAttribute AdminDtos.PaymentProofRequest request
    ) {
        return paymentService.submitTenantProof(paymentId, currentUserService.requireCurrentUserEntity(), request);
    }

    @PatchMapping("/{paymentId}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public PortalDtos.PaymentReceiptResponse confirm(
        @PathVariable UUID paymentId,
        @Valid @ModelAttribute AdminDtos.PaymentConfirmationRequest request
    ) {
        return paymentService.confirmPayment(paymentId, currentUserService.requireCurrentUserEntity(), request);
    }
}
