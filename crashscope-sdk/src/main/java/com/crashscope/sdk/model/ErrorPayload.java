package com.crashscope.sdk.model;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class ErrorPayload {
    private String dsnKey;
    private String exceptionType;
    private String message;
    private String stackTrace;
    private String level;
    private String requestUrl;
    private String requestMethod;
    private Map<String, String> requestHeaders;
    private long heapMemoryMb;
    private String threadName;
    private String serverName;
    private String appVersion;
    private List<Breadcrumb> breadcrumbs;
    private Map<String, String> tags;
    private Instant timestamp;
}
