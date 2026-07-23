package com.payflow.fraudservice.service;

import com.payflow.commons.dto.user.UserCreatedEvent;
import com.payflow.commons.dto.user.UserKycResultEvent;
import com.payflow.commons.enums.kyc.Kyc_Result;
import com.payflow.fraudservice.producer.UserKycResultProducer;
import com.payflow.fraudservice.service.rule.KYCRule;
import com.payflow.fraudservice.service.rule.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class KYCAnalysisService {

    private final List<KYCRule> kycRules;
    private final UserKycResultProducer userKycResultProducer;

    private static final int REJECTED_THRESHOLD = 70;
    private static final int MANUAL_REVIEW_THRESHOLD = 40;

    public void analyze(UserCreatedEvent event) {
        log.info("Iniciando análise KYC para usuário: {}", event.getUserId());

        UserContext userContext = UserContext.builder()
                .userId(event.getUserId())
                .name(event.getName())
                .email(event.getEmail())
                .document(event.getDocument())
                .documentType(event.getDocumentType())
                .createdAt(event.getCreatedAt())
                .build();

        int score = 0;
        List<String> triggeredRules = new ArrayList<>();

        for (KYCRule rule : kycRules) {
            if (rule.matches(userContext)) {
                score += rule.weight();
                triggeredRules.add(rule.code());
                log.info("Regra acionada: {} (peso: {})", rule.code(), rule.weight());
            }
        }

        Kyc_Result result = determineResult(score);
        String reason = buildReason(score, triggeredRules);

        UserKycResultEvent resultEvent = UserKycResultEvent.builder()
                .userId(event.getUserId())
                .result(result)
                .score(score)
                .triggeredRules(triggeredRules)
                .reason(reason)
                .analyzedAt(LocalDateTime.now())
                .build();

        userKycResultProducer.send(resultEvent);

        log.info("Análise KYC concluída. UserId={}, Result={}, Score={}, TriggeredRules={}",
                event.getUserId(), result, score, triggeredRules);
    }

    private Kyc_Result determineResult(int score) {
        if (score >= REJECTED_THRESHOLD) {
            return Kyc_Result.REJECTED;
        } else if (score >= MANUAL_REVIEW_THRESHOLD) {
            return Kyc_Result.MANUAL_REVIEW;
        } else {
            return Kyc_Result.APPROVED;
        }
    }

    private String buildReason(int score, List<String> triggeredRules) {
        if (triggeredRules.isEmpty()) {
            return "Nenhuma regra de KYC acionada. Usuário aprovado automaticamente.";
        }

        return String.format("Score: %d. Regras acionadas: %s.", score, String.join(", ", triggeredRules));
    }
}
