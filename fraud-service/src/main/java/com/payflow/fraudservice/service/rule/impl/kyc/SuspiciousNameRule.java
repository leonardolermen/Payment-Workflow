package com.payflow.fraudservice.service.rule.impl.kyc;

import com.payflow.fraudservice.service.rule.KYCRule;
import com.payflow.fraudservice.service.rule.UserContext;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SuspiciousNameRule implements KYCRule {

    private static final List<String> SUSPICIOUS_NAMES = List.of(
            "test",
            "admin",
            "root",
            "user",
            "demo",
            "dummy",
            "fake",
            "sample",
            "example",
            "placeholder"
    );

    @Override
    public String code() {
        return "SUSPICIOUS_NAME";
    }

    @Override
    public int weight() {
        return 30;
    }

    @Override
    public boolean matches(UserContext userContext) {
        if (userContext.getName() == null) {
            return false;
        }
        
        String name = userContext.getName().toLowerCase();
        return SUSPICIOUS_NAMES.stream()
                .anyMatch(suspicious -> name.contains(suspicious));
    }
}
