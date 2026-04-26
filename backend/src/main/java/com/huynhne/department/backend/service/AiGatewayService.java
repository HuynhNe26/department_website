package com.huynhne.department.backend.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.huynhne.department.backend.config.AppProperties;
import com.huynhne.department.backend.domain.ContractStatus;
import com.huynhne.department.backend.domain.User;
import com.huynhne.department.backend.dto.ai.AiDtos;
import com.huynhne.department.backend.repository.ContractRepository;
import com.huynhne.department.backend.repository.PaymentReceiptRepository;
import com.huynhne.department.backend.repository.UtilitySnapshotRepository;

@Service
public class AiGatewayService {

    private final RestClient restClient;
    private final UtilitySnapshotRepository utilitySnapshotRepository;
    private final PaymentReceiptRepository paymentReceiptRepository;
    private final ContractRepository contractRepository;
    private final ChatService chatService;

    public AiGatewayService(
        RestClient.Builder restClientBuilder,
        AppProperties properties,
        UtilitySnapshotRepository utilitySnapshotRepository,
        PaymentReceiptRepository paymentReceiptRepository,
        ContractRepository contractRepository,
        ChatService chatService
    ) {
        this.restClient = restClientBuilder.baseUrl(properties.getAi().getBaseUrl()).build();
        this.utilitySnapshotRepository = utilitySnapshotRepository;
        this.paymentReceiptRepository = paymentReceiptRepository;
        this.contractRepository = contractRepository;
        this.chatService = chatService;
    }

    public AiDtos.AskResponse ask(User user, AiDtos.AskRequest request) {
        AiDtos.AskResponse response;
        try {
            AiDtos.AgentResponse agentResponse = restClient.post()
                .uri("/ask")
                .body(new AiDtos.AgentPayload(user.getId(), request.question()))
                .retrieve()
                .body(AiDtos.AgentResponse.class);
            response = new AiDtos.AskResponse(
                agentResponse != null ? agentResponse.answer() : fallbackAnswer(user, request.question()),
                agentResponse != null ? agentResponse.references() : List.of("fallback-statistics"),
                Instant.now()
            );
        } catch (Exception ignored) {
            response = new AiDtos.AskResponse(fallbackAnswer(user, request.question()), List.of("database-summary"), Instant.now());
        }
        chatService.appendAiMessage(user, response.answer());
        return response;
    }

    private String fallbackAnswer(User user, String question) {
        LocalDate month = LocalDate.now().withDayOfMonth(1);
        var currentUtility = utilitySnapshotRepository.findByUserIdAndBillingMonth(user.getId(), month).orElse(null);
        var contract = contractRepository.findFirstByUserIdAndStatusOrderByEndDateDesc(user.getId(), ContractStatus.ACTIVE)
            .orElse(null);
        BigDecimal totalPaid = paymentReceiptRepository.findTop12ByUserIdOrderByBillingMonthDesc(user.getId()).stream()
            .map(item -> item.getAmount() == null ? BigDecimal.ZERO : item.getAmount())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> sections = new ArrayList<>();
        sections.add("Cau hoi: " + question);
        if (currentUtility != null) {
            sections.add("Ky hien tai " + month + ": dien " + currentUtility.getElectricityUsage() + " kWh, nuoc "
                + currentUtility.getWaterUsage() + " m3, tong " + currentUtility.getTotalCost() + " VND.");
        }
        if (contract != null) {
            sections.add("Hop dong phong " + contract.getRoom().getCode() + " het han vao " + contract.getEndDate() + ".");
        }
        sections.add("Tong gia tri phieu thu 12 ky gan nhat: " + totalPaid + " VND.");
        sections.add("AI fallback dang doc truc tiep tu database vi agent ngoai chua san sang.");
        return String.join(" ", sections);
    }
}
