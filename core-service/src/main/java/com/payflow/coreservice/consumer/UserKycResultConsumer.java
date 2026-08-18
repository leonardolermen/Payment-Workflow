package com.payflow.coreservice.consumer;

import com.payflow.commons.dto.user.UserKycResultEvent;
import com.payflow.commons.enums.kyc.Kyc_Result;
import com.payflow.commons.enums.user.User_Status;
import com.payflow.coreservice.model.User;
import com.payflow.coreservice.repository.UserRepository;
import com.payflow.coreservice.services.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserKycResultConsumer {

    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @KafkaListener(
            topics = "payflow.user.kyc.result",
            groupId = "user-kyc-result-group",
            containerFactory = "userKycResultListenerContainerFactory"
    )
    public void handleUserKycResult(UserKycResultEvent event) {
        log.info("Resultado KYC recebido. UserId={}, Result={}, Score={}",
                event.getUserId(), event.getResult(), event.getScore());

        try {
            Optional<User> userOptional = userRepository.findByUuid(event.getUserId());

            if (userOptional.isEmpty()) {
                log.error("Usuário não encontrado para atualização de KYC. UserId={}", event.getUserId());
                return;
            }

            User user = userOptional.get();
            User_Status newStatus = mapKycResultToUserStatus(event.getResult());

            user.setStatus(newStatus);
            userRepository.save(user);

            log.info("Status do usuário atualizado. UserId={}, OldStatus={}, NewStatus={}",
                    event.getUserId(), user.getStatus(), newStatus);

            notificationService.sendKycResultNotification(user, event);

        } catch (Exception e) {
            log.error("Erro ao processar resultado KYC. UserId={} Erro={}",
                    event.getUserId(), e.getMessage(), e);
            throw e;
        }
    }

    private User_Status mapKycResultToUserStatus(Kyc_Result result) {
        return switch (result) {
            case APPROVED -> User_Status.ACTIVE;
            case REJECTED -> User_Status.BLOCKED;
            case MANUAL_REVIEW -> User_Status.UNDER_REVIEW;
        };
    }
}
