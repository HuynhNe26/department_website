package com.huynhne.department.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.huynhne.department.backend.dto.portal.PortalDtos;
import com.huynhne.department.backend.security.CurrentUserService;
import com.huynhne.department.backend.service.TenantPortalService;

@RestController
@RequestMapping("/api/users")
public class CurrentUserController {

    private final CurrentUserService currentUserService;
    private final TenantPortalService tenantPortalService;

    public CurrentUserController(CurrentUserService currentUserService, TenantPortalService tenantPortalService) {
        this.currentUserService = currentUserService;
        this.tenantPortalService = tenantPortalService;
    }

    @GetMapping("/me")
    public PortalDtos.MeResponse me() {
        return tenantPortalService.myOverview(currentUserService.requireCurrentUserEntity());
    }
}
