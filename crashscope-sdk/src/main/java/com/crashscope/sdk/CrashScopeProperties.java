package com.crashscope.sdk;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "crashscope")
public class CrashScopeProperties {
    
    private String dsnKey;
    private String serverUrl = "http://localhost:8080";
    private String appVersion = "1.0.0";
    private String environment = "production";
    private boolean enabled = true;
    
}
