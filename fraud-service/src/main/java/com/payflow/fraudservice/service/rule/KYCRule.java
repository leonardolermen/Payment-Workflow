package com.payflow.fraudservice.service.rule;

public interface KYCRule {

    String code();

    int weight();

    boolean matches(UserContext userContext);
}
