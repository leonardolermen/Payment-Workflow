package com.payflow.fraudservice.service.rule.impl.kyc;

import com.payflow.fraudservice.service.rule.KYCRule;
import com.payflow.fraudservice.service.rule.UserContext;
import org.springframework.stereotype.Component;

@Component
public class InvalidDocumentRule implements KYCRule {

    @Override
    public String code() {
        return "INVALID_DOCUMENT";
    }

    @Override
    public int weight() {
        return 80;
    }

    @Override
    public boolean matches(UserContext userContext) {
        if (userContext.getDocument() == null || userContext.getDocumentType() == null) {
            return true;
        }
        
        String document = userContext.getDocument().replaceAll("[^0-9]", "");
        String documentType = userContext.getDocumentType().toUpperCase();
        
        return switch (documentType) {
            case "CPF" -> !isValidCPF(document);
            case "CNPJ" -> !isValidCNPJ(document);
            default -> true;
        };
    }

    private boolean isValidCPF(String cpf) {
        if (cpf == null || cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        
        try {
            int digit1 = calculateCPFDigit(cpf, 9);
            int digit2 = calculateCPFDigit(cpf, 10);
            return cpf.equals(cpf.substring(0, 9) + digit1 + digit2);
        } catch (Exception e) {
            return false;
        }
    }

    private int calculateCPFDigit(String cpf, int position) {
        int sum = 0;
        int weight = position + 1;
        
        for (int i = 0; i < position; i++) {
            sum += (cpf.charAt(i) - '0') * weight--;
        }
        
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }

    private boolean isValidCNPJ(String cnpj) {
        if (cnpj == null || cnpj.length() != 14 || cnpj.matches("(\\d)\\1{13}")) {
            return false;
        }
        
        try {
            int digit1 = calculateCNPJDigit(cnpj, 12);
            int digit2 = calculateCNPJDigit(cnpj, 13);
            return cnpj.equals(cnpj.substring(0, 12) + digit1 + digit2);
        } catch (Exception e) {
            return false;
        }
    }

    private int calculateCNPJDigit(String cnpj, int position) {
        int sum = 0;
        int weight = 2;
        
        for (int i = position - 1; i >= 0; i--) {
            sum += (cnpj.charAt(i) - '0') * weight++;
            if (weight > 9) weight = 2;
        }
        
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
