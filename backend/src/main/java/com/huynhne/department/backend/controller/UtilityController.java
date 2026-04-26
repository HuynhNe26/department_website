package com.huynhne.department.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.huynhne.department.backend.dto.portal.PortalDtos;
import com.huynhne.department.backend.security.CurrentUserService;
import com.huynhne.department.backend.service.UtilityService;

@RestController
@RequestMapping("/api/utilities")
public class UtilityController {

    private final UtilityService utilityService;
    private final CurrentUserService currentUserService;

    public UtilityController(UtilityService utilityService, CurrentUserService currentUserService) {
        this.utilityService = utilityService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/me")
    public List<PortalDtos.UtilitySnapshotResponse> myUtilities() {
        return utilityService.myUtilities(currentUserService.requireCurrentUserEntity().getId());
    }
}
