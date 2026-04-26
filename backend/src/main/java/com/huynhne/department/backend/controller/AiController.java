package com.huynhne.department.backend.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.huynhne.department.backend.dto.ai.AiDtos;
import com.huynhne.department.backend.security.CurrentUserService;
import com.huynhne.department.backend.service.AiGatewayService;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiGatewayService aiGatewayService;
    private final CurrentUserService currentUserService;

    public AiController(AiGatewayService aiGatewayService, CurrentUserService currentUserService) {
        this.aiGatewayService = aiGatewayService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/ask")
    public AiDtos.AskResponse ask(@Valid @RequestBody AiDtos.AskRequest request) {
        return aiGatewayService.ask(currentUserService.requireCurrentUserEntity(), request);
    }
}
