package com.huynhne.department.backend.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.huynhne.department.backend.dto.admin.AdminDtos;
import com.huynhne.department.backend.dto.portal.PortalDtos;
import com.huynhne.department.backend.security.CurrentUserService;
import com.huynhne.department.backend.service.IncidentService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;

@Validated
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService incidentService;
    private final CurrentUserService currentUserService;

    public IncidentController(IncidentService incidentService, CurrentUserService currentUserService) {
        this.incidentService = incidentService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/me")
    public List<PortalDtos.IncidentResponse> myIncidents() {
        return incidentService.myIncidents(currentUserService.requireCurrentUserEntity().getId());
    }

    @PostMapping
    public PortalDtos.IncidentResponse create(@Valid @ModelAttribute PortalDtos.IncidentCreateRequest request) {
        return incidentService.create(currentUserService.requireCurrentUserEntity(), request);
    }

    @PatchMapping("/{incidentId}")
    @PreAuthorize("hasAnyRole('ADMIN','SECURITY_ANALYST')")
    public PortalDtos.IncidentResponse update(
        @PathVariable UUID incidentId,
        @Valid @ModelAttribute AdminDtos.IncidentUpdateRequest request
    ) {
        return incidentService.updateStatus(incidentId, currentUserService.requireCurrentUserEntity(), request);
    }
}
