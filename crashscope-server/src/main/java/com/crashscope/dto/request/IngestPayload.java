package com.crashscope.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class IngestPayload {

    @NotBlank(message = "Exception type cannot be blank")
    private String exceptionType;

    private String message;
    private String stackTrace;
    
    private String level;
    
    private String requestUrl;
    private String requestMethod;
    private Map<String, String> requestHeaders;
    
    private Integer heapMemoryMb;
    private String threadName;
    private String serverName;
    private String appVersion;
    
    private List<BreadcrumbDto> breadcrumbs;
    private Map<String, String> tags;
    
    private String timestamp;
}
