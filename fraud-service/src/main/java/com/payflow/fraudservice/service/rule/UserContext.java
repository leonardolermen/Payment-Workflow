package com.payflow.fraudservice.service.rule;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Getter
public class UserContext {

    private UUID userId;
    private String name;
    private String email;
    private String document;
    private String documentType;
    private LocalDateTime createdAt;
}
