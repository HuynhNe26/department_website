package com.huynhne.department.backend.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.huynhne.department.backend.dto.admin.AdminDtos;
import com.huynhne.department.backend.dto.portal.PortalDtos;
import com.huynhne.department.backend.service.AdminService;
import com.huynhne.department.backend.service.IncidentService;
import com.huynhne.department.backend.service.PaymentService;
import com.huynhne.department.backend.service.UtilityService;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('ADMIN','SECURITY_ANALYST')")
public class AdminController {

    private final AdminService adminService;
    private final UtilityService utilityService;
    private final PaymentService paymentService;
    private final IncidentService incidentService;

    public AdminController(
        AdminService adminService,
        UtilityService utilityService,
        PaymentService paymentService,
        IncidentService incidentService
    ) {
        this.adminService = adminService;
        this.utilityService = utilityService;
        this.paymentService = paymentService;
        this.incidentService = incidentService;
    }

    @GetMapping("/dashboard")
    public AdminDtos.DashboardResponse dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/users")
    public List<AdminDtos.UserSummaryResponse> users() {
        return adminService.listUsers();
    }

    @GetMapping("/rooms")
    public List<AdminDtos.RoomSummaryResponse> rooms() {
        return adminService.listRooms();
    }

    @PostMapping("/rooms")
    public AdminDtos.RoomSummaryResponse createRoom(@Valid @RequestBody AdminDtos.RoomRequest request) {
        return adminService.createRoom(request);
    }

    @PostMapping("/contracts")
    public PortalDtos.ContractSummaryResponse createContract(@Valid @RequestBody AdminDtos.ContractRequest request) {
        return adminService.createContract(request);
    }

    @PostMapping("/utilities")
    public PortalDtos.UtilitySnapshotResponse createUtility(@Valid @ModelAttribute AdminDtos.UtilitySnapshotCreateRequest request) {
        return utilityService.createSnapshot(request);
    }

    @GetMapping("/utilities")
    public List<PortalDtos.UtilitySnapshotResponse> utilitiesByMonth(@RequestParam java.time.LocalDate month) {
        return utilityService.byMonth(month);
    }

    @GetMapping("/payments")
    public List<PortalDtos.PaymentReceiptResponse> paymentsByMonth(@RequestParam java.time.LocalDate month) {
        return paymentService.byMonth(month);
    }

    @GetMapping("/incidents")
    public List<PortalDtos.IncidentResponse> incidents() {
        return incidentService.adminIncidents();
    }
}
