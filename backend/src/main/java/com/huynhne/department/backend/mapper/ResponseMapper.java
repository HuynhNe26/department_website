package com.huynhne.department.backend.mapper;

import java.util.Optional;

import com.huynhne.department.backend.domain.ChatConversation;
import com.huynhne.department.backend.domain.ChatMessage;
import com.huynhne.department.backend.domain.Contract;
import com.huynhne.department.backend.domain.IncidentReport;
import com.huynhne.department.backend.domain.LoginAudit;
import com.huynhne.department.backend.domain.PaymentReceipt;
import com.huynhne.department.backend.domain.Room;
import com.huynhne.department.backend.domain.User;
import com.huynhne.department.backend.domain.UserHabitProfile;
import com.huynhne.department.backend.domain.UtilitySnapshot;
import com.huynhne.department.backend.dto.admin.AdminDtos;
import com.huynhne.department.backend.dto.auth.AuthDtos;
import com.huynhne.department.backend.dto.chat.ChatDtos;
import com.huynhne.department.backend.dto.portal.PortalDtos;

public final class ResponseMapper {

    private ResponseMapper() {
    }

    public static AuthDtos.UserSessionResponse toSession(User user) {
        return new AuthDtos.UserSessionResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getAvatarUrl(),
            user.getRole(),
            user.getStatus(),
            user.getLastLoginAt()
        );
    }

    public static AdminDtos.UserSummaryResponse toUserSummary(User user) {
        return new AdminDtos.UserSummaryResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getRole(),
            user.getStatus(),
            user.getAvatarUrl(),
            user.getLastLoginAt()
        );
    }

    public static AdminDtos.RoomSummaryResponse toRoomSummary(Room room) {
        return new AdminDtos.RoomSummaryResponse(
            room.getId(),
            room.getCode(),
            room.getFloorNumber(),
            room.getAreaSquareMeters(),
            room.getMonthlyRent(),
            room.getDepositAmount(),
            room.getMaxOccupants(),
            room.getStatus(),
            room.getNote()
        );
    }

    public static AdminDtos.LoginAuditResponse toLoginAudit(LoginAudit audit) {
        return new AdminDtos.LoginAuditResponse(
            audit.getId(),
            audit.getEmail(),
            audit.getSuccessful(),
            audit.getIpAddress(),
            audit.getUserAgent(),
            audit.getFailureReason(),
            audit.getLoggedInAt()
        );
    }

    public static PortalDtos.ContractSummaryResponse toContractSummary(Contract contract) {
        return new PortalDtos.ContractSummaryResponse(
            contract.getId(),
            contract.getRoom().getCode(),
            contract.getStartDate(),
            contract.getEndDate(),
            contract.getMonthlyRent(),
            contract.getSecurityDeposit(),
            contract.getBenefits(),
            contract.getStatus()
        );
    }

    public static PortalDtos.UtilitySnapshotResponse toUtilitySummary(UtilitySnapshot snapshot) {
        return new PortalDtos.UtilitySnapshotResponse(
            snapshot.getId(),
            snapshot.getBillingMonth(),
            snapshot.getElectricityUsage(),
            snapshot.getElectricityCost(),
            snapshot.getWaterUsage(),
            snapshot.getWaterCost(),
            snapshot.getTotalCost(),
            snapshot.getElectricityImageUrl(),
            snapshot.getWaterImageUrl()
        );
    }

    public static PortalDtos.PaymentReceiptResponse toPaymentSummary(PaymentReceipt receipt) {
        return new PortalDtos.PaymentReceiptResponse(
            receipt.getId(),
            receipt.getBillingMonth(),
            receipt.getAmount(),
            receipt.getStatus(),
            receipt.getTenantReceiptImageUrl(),
            receipt.getAdminConfirmationImageUrl(),
            receipt.getConfirmedAt(),
            receipt.getNote()
        );
    }

    public static PortalDtos.IncidentResponse toIncidentSummary(IncidentReport report) {
        return new PortalDtos.IncidentResponse(
            report.getId(),
            report.getTitle(),
            report.getDescription(),
            report.getPriority(),
            report.getStatus(),
            report.getAttachmentUrl(),
            report.getResolutionNote(),
            report.getCreatedAt()
        );
    }

    public static PortalDtos.HabitProfileResponse toHabitSummary(UserHabitProfile profile) {
        return new PortalDtos.HabitProfileResponse(
            profile.getAverageElectricityUsage(),
            profile.getAverageWaterUsage(),
            profile.getPreferredPaymentDay(),
            profile.getNotes()
        );
    }

    public static ChatDtos.ConversationResponse toConversation(ChatConversation conversation) {
        return new ChatDtos.ConversationResponse(
            conversation.getId(),
            conversation.getTenant().getId(),
            Optional.ofNullable(conversation.getAdmin()).map(User::getId).orElse(null),
            conversation.getTopic(),
            conversation.getActive(),
            conversation.getUpdatedAt()
        );
    }

    public static ChatDtos.MessageResponse toMessage(ChatMessage message) {
        return new ChatDtos.MessageResponse(
            message.getId(),
            message.getConversation().getId(),
            Optional.ofNullable(message.getSenderUser()).map(User::getId).orElse(null),
            message.getSenderType(),
            message.getMessageType(),
            message.getContent(),
            message.getAttachmentUrl(),
            message.getCreatedAt()
        );
    }
}
