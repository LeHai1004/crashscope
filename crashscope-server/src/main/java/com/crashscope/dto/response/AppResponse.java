package com.crashscope.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class AppResponse {
    private UUID id;
    private String name;
    private String slug;
    private String dsnKey;
    private String platform;
    private String environment;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
