package com.payflow.fraudservice.producer;

import com.payflow.commons.dto.user.UserKycResultEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserKycResultProducer {

    private static final String TOPIC = "payflow.user.kyc.result";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void send(UserKycResultEvent result) {

        log.info(
                "Enviando resultado KYC. UserId={}, Result={}, Score={}",
                result.getUserId(),
                result.getResult(),
                result.getScore()
        );

        kafkaTemplate.send(
                TOPIC,
                result.getUserId().toString(),
                result
        );

        log.info(
                "Resultado KYC enviado com sucesso. UserId={}",
                result.getUserId()
        );
    }
}