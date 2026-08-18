package com.payflow.coreservice.services;

import com.payflow.commons.dto.user.UserKycResultEvent;
import com.payflow.coreservice.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    public void sendKycResultNotification(User user, UserKycResultEvent event) {
        String message = buildKycResultMessage(user, event);
        
        log.info("📧 Enviando notificação KYC para usuário: {} | Email: {} | Resultado: {}",
                user.getName(), user.getEmail(), event.getResult());
        
        log.info("📧 Conteúdo da notificação: {}", message);
        
        // TODO: Implementar envio real de email no futuro
        // Por enquanto, apenas logamos a notificação
        log.info("✅ Notificação KYC enviada com sucesso (simulado via log)");
    }

    private String buildKycResultMessage(User user, UserKycResultEvent event) {
        StringBuilder message = new StringBuilder();
        message.append("Olá ").append(user.getName()).append(",\n\n");
        
        switch (event.getResult()) {
            case APPROVED:
                message.append("Sua conta foi aprovada com sucesso! ");
                message.append("Você já pode realizar transações em nossa plataforma.\n");
                break;
            case REJECTED:
                message.append("Infelizmente, sua conta não foi aprovada. ");
                message.append("Motivo: ").append(event.getReason()).append("\n");
                message.append("Se você acredita que isso é um erro, entre em contato com nosso suporte.\n");
                break;
            case MANUAL_REVIEW:
                message.append("Sua conta está em análise manual. ");
                message.append("Nossa equipe irá revisar seus dados em breve.\n");
                message.append("Score de risco: ").append(event.getScore()).append("\n");
                break;
        }
        
        message.append("\nAtenciosamente,\nEquipe PayFlow");
        
        return message.toString();
    }
}
