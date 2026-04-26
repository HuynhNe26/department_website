package com.huynhne.department.backend.dto.admin;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import com.huynhne.department.backend.domain.ContractStatus;
import com.huynhne.department.backend.domain.IncidentStatus;
import com.huynhne.department.backend.domain.PaymentStatus;
import com.huynhne.department.backend.domain.RoleType;
import com.huynhne.department.backend.domain.RoomStatus;
import com.huynhne.department.backend.domain.UserStatus;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record UserSummaryResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        RoleType role,
        UserStatus status,
        String avatarUrl,
        Instant lastLoginAt
    ) {
    }

    public record RoomSummaryResponse(
        UUID id,
        String code,
        Integer floorNumber,
        BigDecimal areaSquareMeters,
        BigDecimal monthlyRent,
        BigDecimal depositAmount,
        Integer maxOccupants,
        RoomStatus status,
        String note
    ) {
    }

    public record LoginAuditResponse(
        UUID id,
        String email,
        Boolean successful,
        String ipAddress,
        String userAgent,
        String failureReason,
        Instant loggedInAt
    ) {
    }

    public record DashboardResponse(
        long totalUsers,
        long totalTenants,
        long totalRooms,
        long activeContracts,
        long pendingPayments,
        long openIncidents,
        List<LoginAuditResponse> recentLogins
    ) {
    }

    @Getter
    @Setter
    public static class RoomRequest {
        @NotBlank
        @Size(max = 32)
        private String code;

        @NotNull
        @Min(1)
        private Integer floorNumber;

        @NotNull
        @Positive
        private BigDecimal areaSquareMeters;

        @NotNull
        @Positive
        private BigDecimal monthlyRent;

        @NotNull
        @Positive
        private BigDecimal depositAmount;

        @NotNull
        @Min(1)
        private Integer maxOccupants;

        @NotNull
        private RoomStatus status;

        private String note;
    }

    @Getter
    @Setter
    public static class ContractRequest {
        @NotNull
        private UUID userId;

        @NotNull
        private UUID roomId;

        @NotNull
        private LocalDate startDate;

        @NotNull
        private LocalDate endDate;

        @NotNull
        @Positive
        private BigDecimal monthlyRent;

        @NotNull
        @Positive
        private BigDecimal securityDeposit;

        private String benefits;
    }

    @Getter
    @Setter
    public static class UtilitySnapshotCreateRequest {
        @NotNull
        private UUID roomId;

        @NotNull
        private UUID userId;

        @NotNull
        private LocalDate billingMonth;

        @NotNull
        @PositiveOrZero
        private BigDecimal electricityPrevious;

        @NotNull
        @PositiveOrZero
        private BigDecimal electricityCurrent;

        @NotNull
        @Positive
        private BigDecimal electricityUnitPrice;

        @NotNull
        @PositiveOrZero
        private BigDecimal waterPrevious;

        @NotNull
        @PositiveOrZero
        private BigDecimal waterCurrent;

        @NotNull
        @Positive
        private BigDecimal waterUnitPrice;

        private MultipartFile electricityImage;
        private MultipartFile waterImage;
    }

    @Getter
    @Setter
    public static class PaymentProofRequest {
        private MultipartFile tenantReceiptImage;
        private String note;
    }

    @Getter
    @Setter
    public static class PaymentConfirmationRequest {
        @NotNull
        @Positive
        private BigDecimal amount;

        private MultipartFile adminConfirmationImage;
        private String note;
    }

    @Getter
    @Setter
    public static class IncidentUpdateRequest {
        @NotNull
        private IncidentStatus status;

        private String resolutionNote;
    }
}
