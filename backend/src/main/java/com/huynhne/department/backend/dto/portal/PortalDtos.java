package com.huynhne.department.backend.dto.portal;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import com.huynhne.department.backend.domain.ContractStatus;
import com.huynhne.department.backend.domain.IncidentPriority;
import com.huynhne.department.backend.domain.IncidentStatus;
import com.huynhne.department.backend.domain.PaymentStatus;
import com.huynhne.department.backend.domain.RoleType;
import com.huynhne.department.backend.domain.UserStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

public final class PortalDtos {

    private PortalDtos() {
    }

    public record ContractSummaryResponse(
        UUID id,
        String roomCode,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal monthlyRent,
        BigDecimal securityDeposit,
        String benefits,
        ContractStatus status
    ) {
    }

    public record UtilitySnapshotResponse(
        UUID id,
        LocalDate billingMonth,
        BigDecimal electricityUsage,
        BigDecimal electricityCost,
        BigDecimal waterUsage,
        BigDecimal waterCost,
        BigDecimal totalCost,
        String electricityImageUrl,
        String waterImageUrl
    ) {
    }

    public record PaymentReceiptResponse(
        UUID id,
        LocalDate billingMonth,
        BigDecimal amount,
        PaymentStatus status,
        String tenantReceiptImageUrl,
        String adminConfirmationImageUrl,
        Instant confirmedAt,
        String note
    ) {
    }

    public record IncidentResponse(
        UUID id,
        String title,
        String description,
        IncidentPriority priority,
        IncidentStatus status,
        String attachmentUrl,
        String resolutionNote,
        Instant createdAt
    ) {
    }

    public record HabitProfileResponse(
        BigDecimal averageElectricityUsage,
        BigDecimal averageWaterUsage,
        Integer preferredPaymentDay,
        String notes
    ) {
    }

    public record MeResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        String avatarUrl,
        RoleType role,
        UserStatus status,
        ContractSummaryResponse contract,
        UtilitySnapshotResponse currentMonthUtility,
        List<UtilitySnapshotResponse> recentUtilities,
        List<PaymentReceiptResponse> recentPayments,
        HabitProfileResponse habits
    ) {
    }

    @Getter
    @Setter
    public static class IncidentCreateRequest {
        @NotBlank
        @Size(max = 180)
        private String title;

        @NotBlank
        private String description;

        @NotNull
        private IncidentPriority priority;

        private MultipartFile attachment;
    }
}
