package com.payflow.fraudservice.service.rule.impl.kyc;

import com.payflow.commons.dto.user.UserResponse;
import com.payflow.fraudservice.client.CoreServiceClient;
import com.payflow.fraudservice.service.rule.KYCRule;
import com.payflow.fraudservice.service.rule.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DuplicateEmailRule implements KYCRule {

    private final CoreServiceClient coreServiceClient;

    @Override
    public String code() {
        return "DUPLICATE_EMAIL";
    }

    @Override
    public int weight() {
        return 40;
    }

    @Override
    public boolean matches(UserContext userContext) {
        if (userContext.getEmail() == null) {
            return false;
        }
        
        try {
            List<UserResponse> users = coreServiceClient.getAllUsers();
            
            return users.stream()
                    .filter(user -> !user.getUuid().equals(userContext.getUserId()))
                    .anyMatch(user -> user.getEmail() != null && 
                                   user.getEmail().equalsIgnoreCase(userContext.getEmail()));
        } catch (Exception e) {
            log.error("Erro ao verificar email duplicado: {}", e.getMessage());
            return false;
        }
    }
}
