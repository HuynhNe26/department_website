package com.huynhne.department.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.huynhne.department.backend.domain.Contract;
import com.huynhne.department.backend.domain.ContractStatus;
import com.huynhne.department.backend.domain.RoleType;
import com.huynhne.department.backend.domain.Room;
import com.huynhne.department.backend.dto.admin.AdminDtos;
import com.huynhne.department.backend.exception.AppException;
import com.huynhne.department.backend.mapper.ResponseMapper;
import com.huynhne.department.backend.repository.ContractRepository;
import com.huynhne.department.backend.repository.IncidentReportRepository;
import com.huynhne.department.backend.repository.LoginAuditRepository;
import com.huynhne.department.backend.repository.PaymentReceiptRepository;
import com.huynhne.department.backend.repository.RoomRepository;
import com.huynhne.department.backend.repository.UserRepository;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final ContractRepository contractRepository;
    private final PaymentReceiptRepository paymentReceiptRepository;
    private final IncidentReportRepository incidentReportRepository;
    private final LoginAuditRepository loginAuditRepository;

    public AdminService(
        UserRepository userRepository,
        RoomRepository roomRepository,
        ContractRepository contractRepository,
        PaymentReceiptRepository paymentReceiptRepository,
        IncidentReportRepository incidentReportRepository,
        LoginAuditRepository loginAuditRepository
    ) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.contractRepository = contractRepository;
        this.paymentReceiptRepository = paymentReceiptRepository;
        this.incidentReportRepository = incidentReportRepository;
        this.loginAuditRepository = loginAuditRepository;
    }

    @Transactional(readOnly = true)
    public AdminDtos.DashboardResponse dashboard() {
        List<AdminDtos.LoginAuditResponse> recentLogins = loginAuditRepository.findTop20ByOrderByLoggedInAtDesc()
            .stream()
            .map(ResponseMapper::toLoginAudit)
            .toList();
        long pendingPayments = paymentReceiptRepository.findAll().stream()
            .filter(payment -> payment.getStatus() == com.huynhne.department.backend.domain.PaymentStatus.PENDING)
            .count();
        long openIncidents = incidentReportRepository.findAll().stream()
            .filter(incident -> incident.getStatus() != com.huynhne.department.backend.domain.IncidentStatus.CLOSED
                && incident.getStatus() != com.huynhne.department.backend.domain.IncidentStatus.RESOLVED)
            .count();

        return new AdminDtos.DashboardResponse(
            userRepository.count(),
            userRepository.findAllByRoleOrderByCreatedAtDesc(RoleType.TENANT).size(),
            roomRepository.count(),
            contractRepository.findAllByStatusOrderByEndDateAsc(ContractStatus.ACTIVE).size(),
            pendingPayments,
            openIncidents,
            recentLogins
        );
    }

    @Transactional(readOnly = true)
    public List<AdminDtos.UserSummaryResponse> listUsers() {
        return userRepository.findAll().stream()
            .map(ResponseMapper::toUserSummary)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminDtos.RoomSummaryResponse> listRooms() {
        return roomRepository.findAll().stream()
            .map(ResponseMapper::toRoomSummary)
            .toList();
    }

    @Transactional
    public AdminDtos.RoomSummaryResponse createRoom(AdminDtos.RoomRequest request) {
        roomRepository.findByCodeIgnoreCase(request.getCode()).ifPresent(existing -> {
            throw new AppException(HttpStatus.CONFLICT, "Mã phòng đã tồn tại");
        });
        Room room = Room.builder()
            .code(request.getCode().toUpperCase())
            .floorNumber(request.getFloorNumber())
            .areaSquareMeters(request.getAreaSquareMeters())
            .monthlyRent(request.getMonthlyRent())
            .depositAmount(request.getDepositAmount())
            .maxOccupants(request.getMaxOccupants())
            .status(request.getStatus())
            .note(request.getNote())
            .build();
        return ResponseMapper.toRoomSummary(roomRepository.save(room));
    }

    @Transactional
    public com.huynhne.department.backend.dto.portal.PortalDtos.ContractSummaryResponse createContract(AdminDtos.ContractRequest request) {
        var user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));
        var room = roomRepository.findById(request.getRoomId())
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng"));
        Contract contract = Contract.builder()
            .user(user)
            .room(room)
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .monthlyRent(request.getMonthlyRent())
            .securityDeposit(request.getSecurityDeposit())
            .benefits(request.getBenefits())
            .status(ContractStatus.ACTIVE)
            .build();
        return ResponseMapper.toContractSummary(contractRepository.save(contract));
    }
}
