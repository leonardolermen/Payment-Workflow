package com.payflow.fraudservice.consumer;

import com.payflow.commons.dto.user.UserCreatedEvent;
import com.payflow.fraudservice.service.KYCAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserCreatedConsumer {

    private final KYCAnalysisService kycAnalysisService;

    @KafkaListener(
            topics = "payflow.user.created",
            groupId = "user-kyc-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handle(UserCreatedEvent event) {

        log.info(
                "Usuário recebido para análise KYC. UserId={}, Email={}",
                event.getUserId(),
                event.getEmail()
        );

        try {
            kycAnalysisService.analyze(event);

            log.info(
                    "Análise KYC iniciada com sucesso. UserId={}",
                    event.getUserId()
            );

        } catch (Exception e) {

            log.error(
                    "Erro ao processar análise KYC. UserId={} Erro={}",
                    event.getUserId(),
                    e.getMessage(),
                    e
            );

            throw e;
        }
    }
}