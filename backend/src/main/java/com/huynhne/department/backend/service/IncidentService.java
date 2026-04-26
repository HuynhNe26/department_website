package com.huynhne.department.backend.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.huynhne.department.backend.domain.IncidentReport;
import com.huynhne.department.backend.domain.IncidentStatus;
import com.huynhne.department.backend.domain.ContractStatus;
import com.huynhne.department.backend.domain.User;
import com.huynhne.department.backend.dto.admin.AdminDtos;
import com.huynhne.department.backend.dto.portal.PortalDtos;
import com.huynhne.department.backend.exception.AppException;
import com.huynhne.department.backend.mapper.ResponseMapper;
import com.huynhne.department.backend.repository.ContractRepository;
import com.huynhne.department.backend.repository.IncidentReportRepository;

@Service
public class IncidentService {

    private final IncidentReportRepository incidentReportRepository;
    private final ContractRepository contractRepository;
    private final CloudinaryService cloudinaryService;

    public IncidentService(
        IncidentReportRepository incidentReportRepository,
        ContractRepository contractRepository,
        CloudinaryService cloudinaryService
    ) {
        this.incidentReportRepository = incidentReportRepository;
        this.contractRepository = contractRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @Transactional
    public PortalDtos.IncidentResponse create(User user, PortalDtos.IncidentCreateRequest request) {
        var contract = contractRepository.findFirstByUserIdAndStatusOrderByEndDateDesc(user.getId(), ContractStatus.ACTIVE)
            .orElseThrow(() -> new AppException(HttpStatus.BAD_REQUEST, "Người dùng chưa có hợp đồng gắn với phòng"));
        var upload = cloudinaryService.upload(request.getAttachment(), "incidents/" + user.getId());
        IncidentReport report = IncidentReport.builder()
            .user(user)
            .room(contract.getRoom())
            .title(request.getTitle())
            .description(request.getDescription())
            .priority(request.getPriority())
            .status(IncidentStatus.OPEN)
            .attachmentUrl(upload != null ? upload.secureUrl() : null)
            .build();
        return ResponseMapper.toIncidentSummary(incidentReportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public List<PortalDtos.IncidentResponse> myIncidents(UUID userId) {
        return incidentReportRepository.findTop20ByUserIdOrderByCreatedAtDesc(userId).stream()
            .map(ResponseMapper::toIncidentSummary)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PortalDtos.IncidentResponse> adminIncidents() {
        return incidentReportRepository.findTop50ByOrderByCreatedAtDesc().stream()
            .map(ResponseMapper::toIncidentSummary)
            .toList();
    }

    @Transactional
    public PortalDtos.IncidentResponse updateStatus(UUID incidentId, User adminUser, AdminDtos.IncidentUpdateRequest request) {
        var incident = incidentReportRepository.findById(incidentId)
            .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Không tìm thấy yêu cầu sự cố"));
        incident.setStatus(request.getStatus());
        incident.setResolutionNote(request.getResolutionNote());
        if (request.getStatus() == IncidentStatus.RESOLVED || request.getStatus() == IncidentStatus.CLOSED) {
            incident.setResolvedAt(Instant.now());
            incident.setHandledBy(adminUser);
        }
        return ResponseMapper.toIncidentSummary(incidentReportRepository.save(incident));
    }
}
