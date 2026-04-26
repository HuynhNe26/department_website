package com.huynhne.department.backend.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.huynhne.department.backend.domain.ContractStatus;
import com.huynhne.department.backend.domain.User;
import com.huynhne.department.backend.dto.portal.PortalDtos;
import com.huynhne.department.backend.mapper.ResponseMapper;
import com.huynhne.department.backend.repository.ContractRepository;
import com.huynhne.department.backend.repository.PaymentReceiptRepository;
import com.huynhne.department.backend.repository.UserHabitProfileRepository;
import com.huynhne.department.backend.repository.UtilitySnapshotRepository;

@Service
public class TenantPortalService {

    private final ContractRepository contractRepository;
    private final UtilitySnapshotRepository utilitySnapshotRepository;
    private final PaymentReceiptRepository paymentReceiptRepository;
    private final UserHabitProfileRepository habitProfileRepository;

    public TenantPortalService(
        ContractRepository contractRepository,
        UtilitySnapshotRepository utilitySnapshotRepository,
        PaymentReceiptRepository paymentReceiptRepository,
        UserHabitProfileRepository habitProfileRepository
    ) {
        this.contractRepository = contractRepository;
        this.utilitySnapshotRepository = utilitySnapshotRepository;
        this.paymentReceiptRepository = paymentReceiptRepository;
        this.habitProfileRepository = habitProfileRepository;
    }

    @Transactional(readOnly = true)
    public PortalDtos.MeResponse myOverview(User user) {
        var contract = contractRepository.findFirstByUserIdAndStatusOrderByEndDateDesc(user.getId(), ContractStatus.ACTIVE)
            .map(ResponseMapper::toContractSummary)
            .orElse(null);
        LocalDate currentMonth = LocalDate.now().withDayOfMonth(1);
        var currentUtility = utilitySnapshotRepository.findByUserIdAndBillingMonth(user.getId(), currentMonth)
            .map(ResponseMapper::toUtilitySummary)
            .orElse(null);
        List<PortalDtos.UtilitySnapshotResponse> recentUtilities = utilitySnapshotRepository.findTop12ByUserIdOrderByBillingMonthDesc(user.getId())
            .stream()
            .map(ResponseMapper::toUtilitySummary)
            .toList();
        List<PortalDtos.PaymentReceiptResponse> recentPayments = paymentReceiptRepository.findTop12ByUserIdOrderByBillingMonthDesc(user.getId())
            .stream()
            .map(ResponseMapper::toPaymentSummary)
            .toList();
        var habits = habitProfileRepository.findByUserId(user.getId())
            .map(ResponseMapper::toHabitSummary)
            .orElse(null);

        return new PortalDtos.MeResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getAvatarUrl(),
            user.getRole(),
            user.getStatus(),
            contract,
            currentUtility,
            recentUtilities,
            recentPayments,
            habits
        );
    }

    @Transactional(readOnly = true)
    public List<PortalDtos.UtilitySnapshotResponse> myUtilities(User user) {
        return utilitySnapshotRepository.findTop12ByUserIdOrderByBillingMonthDesc(user.getId()).stream()
            .map(ResponseMapper::toUtilitySummary)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PortalDtos.PaymentReceiptResponse> myPayments(User user) {
        return paymentReceiptRepository.findTop12ByUserIdOrderByBillingMonthDesc(user.getId()).stream()
            .map(ResponseMapper::toPaymentSummary)
            .toList();
    }
}
