package com.crashscope.sdk;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "crashscope")
public class CrashScopeProperties {
    private boolean enabled = true;
    private String dsnKey;
    private String serverUrl = "http://localhost:8080";
    private String environment = "production";
}
