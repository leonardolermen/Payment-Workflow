package com.payflow.fraudservice.service.rule.impl.kyc;

import com.payflow.fraudservice.service.rule.KYCRule;
import com.payflow.fraudservice.service.rule.UserContext;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TemporaryEmailRule implements KYCRule {

    private static final List<String> TEMPORARY_DOMAINS = List.of(
            "tempmail.com",
            "guerrillamail.com",
            "10minutemail.com",
            "mailinator.com",
            "trashmail.com",
            "yopmail.com",
            "fakeinbox.com",
            "temp-mail.org",
            "getairmail.com",
            "sharklasers.com"
    );

    @Override
    public String code() {
        return "TEMPORARY_EMAIL";
    }

    @Override
    public int weight() {
        return 50;
    }

    @Override
    public boolean matches(UserContext userContext) {
        if (userContext.getEmail() == null) {
            return false;
        }
        
        String email = userContext.getEmail().toLowerCase();
        return TEMPORARY_DOMAINS.stream()
                .anyMatch(domain -> email.endsWith("@" + domain));
    }
}
