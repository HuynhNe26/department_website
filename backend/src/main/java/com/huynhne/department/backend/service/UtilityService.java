package com.huynhne.department.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.huynhne.department.backend.domain.PaymentReceipt;
import com.huynhne.department.backend.domain.PaymentStatus;
import com.huynhne.department.backend.domain.UserHabitProfile;
import com.huynhne.department.backend.domain.UtilitySnapshot;
import com.huynhne.department.backend.dto.admin.AdminDtos;
import com.huynhne.department.backend.dto.portal.PortalDtos;
import com.huynhne.department.backend.exception.AppException;
import com.huynhne.department.backend.mapper.ResponseMapper;
import com.huynhne.department.backend.repository.PaymentReceiptRepository;
import com.huynhne.department.backend.repository.RoomRepository;
import com.huynhne.department.backend.repository.UserHabitProfileRepository;
import com.huynhne.department.backend.repository.UserRepository;
import com.huynhne.department.backend.repository.UtilitySnapshotRepository;

@Service
public class UtilityService {

    private final UtilitySnapshotRepository utilitySnapshotRepository;
    private final PaymentReceiptRepository paymentReceiptRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final UserHabitProfileRepository habitProfileRepository;
    private final CloudinaryService cloudinaryService;

    public UtilityService(
        UtilitySnapshotRepository utilitySnapshotRepository,
        PaymentReceiptRepository paymentReceiptRepository,
        RoomRepository roomRepository,
        UserRepository userRepository,
        UserHabitProfileRepository habitProfileRepository,
        CloudinaryService cloudinaryService
    ) {
        this.utilitySnapshotRepository = utilitySnapshotRepository;
        this.paymentReceiptRepository = paymentReceiptRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.habitProfileRepository = habitProfileRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @Transactional
    public PortalDtos.UtilitySnapshotResponse createSnapshot(AdminDtos.UtilitySnapshotCreateRequest request) {
        if (request.getBillingMonth().getDayOfMonth() != 1) {
            request.setBillingMonth(request.getBillingMonth().withDayOfMonth(1));
        }
        utilitySnapshotRepository.findByUserIdAndBillingMonth(request.getUserId(), request.getBillingMonth()).ifPresent(existing -> {
            throw new AppException(HttpStatus.CONFLICT, "Tháng này đã có dữ liệu điện nước");
        });
        var room = roomRepository.findById(request.getRoomId())
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng"));
        var user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));

        BigDecimal electricityUsage = request.getElectricityCurrent().subtract(request.getElectricityPrevious());
        BigDecimal waterUsage = request.getWaterCurrent().subtract(request.getWaterPrevious());
        if (electricityUsage.signum() < 0 || waterUsage.signum() < 0) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Chỉ số hiện tại phải lớn hơn hoặc bằng chỉ số cũ");
        }
        BigDecimal electricityCost = electricityUsage.multiply(request.getElectricityUnitPrice()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal waterCost = waterUsage.multiply(request.getWaterUnitPrice()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalCost = electricityCost.add(waterCost);

        var electricityUpload = cloudinaryService.upload(request.getElectricityImage(), "utilities/" + request.getBillingMonth());
        var waterUpload = cloudinaryService.upload(request.getWaterImage(), "utilities/" + request.getBillingMonth());

        UtilitySnapshot snapshot = UtilitySnapshot.builder()
            .room(room)
            .user(user)
            .billingMonth(request.getBillingMonth())
            .electricityPrevious(request.getElectricityPrevious())
            .electricityCurrent(request.getElectricityCurrent())
            .electricityUsage(electricityUsage)
            .electricityUnitPrice(request.getElectricityUnitPrice())
            .electricityCost(electricityCost)
            .waterPrevious(request.getWaterPrevious())
            .waterCurrent(request.getWaterCurrent())
            .waterUsage(waterUsage)
            .waterUnitPrice(request.getWaterUnitPrice())
            .waterCost(waterCost)
            .totalCost(totalCost)
            .electricityImageUrl(electricityUpload != null ? electricityUpload.secureUrl() : null)
            .electricityPublicId(electricityUpload != null ? electricityUpload.publicId() : null)
            .waterImageUrl(waterUpload != null ? waterUpload.secureUrl() : null)
            .waterPublicId(waterUpload != null ? waterUpload.publicId() : null)
            .build();

        UtilitySnapshot savedSnapshot = utilitySnapshotRepository.save(snapshot);
        paymentReceiptRepository.save(PaymentReceipt.builder()
            .user(user)
            .room(room)
            .utilitySnapshot(savedSnapshot)
            .billingMonth(request.getBillingMonth())
            .amount(totalCost)
            .status(PaymentStatus.PENDING)
            .note("Phiếu thu được tạo tự động từ kỳ điện nước")
            .build());

        updateHabitProfile(user.getId());
        return ResponseMapper.toUtilitySummary(savedSnapshot);
    }

    @Transactional(readOnly = true)
    public List<PortalDtos.UtilitySnapshotResponse> myUtilities(java.util.UUID userId) {
        return utilitySnapshotRepository.findTop12ByUserIdOrderByBillingMonthDesc(userId).stream()
            .map(ResponseMapper::toUtilitySummary)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PortalDtos.UtilitySnapshotResponse> byMonth(LocalDate billingMonth) {
        LocalDate month = billingMonth.withDayOfMonth(1);
        return utilitySnapshotRepository.findByBillingMonthOrderByCreatedAtDesc(month).stream()
            .map(ResponseMapper::toUtilitySummary)
            .toList();
    }

    private void updateHabitProfile(java.util.UUID userId) {
        List<UtilitySnapshot> history = utilitySnapshotRepository.findTop12ByUserIdOrderByBillingMonthDesc(userId);
        if (history.isEmpty()) {
            return;
        }
        BigDecimal averageElectricity = average(history.stream().map(UtilitySnapshot::getElectricityUsage).toList());
        BigDecimal averageWater = average(history.stream().map(UtilitySnapshot::getWaterUsage).toList());
        UserHabitProfile profile = habitProfileRepository.findByUserId(userId)
            .orElseGet(() -> UserHabitProfile.builder().user(userRepository.getReferenceById(userId)).build());
        profile.setAverageElectricityUsage(averageElectricity);
        profile.setAverageWaterUsage(averageWater);
        profile.setNotes("Ho so duoc cap nhat tu 12 ky gan nhat");
        habitProfileRepository.save(profile);
    }

    private BigDecimal average(List<BigDecimal> values) {
        return values.stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }
}
