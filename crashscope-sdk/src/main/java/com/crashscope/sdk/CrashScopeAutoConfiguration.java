package com.crashscope.sdk;

import com.crashscope.sdk.aspect.ExceptionCaptureAspect;
import com.crashscope.sdk.sender.HttpErrorSender;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@AutoConfiguration
@EnableConfigurationProperties(CrashScopeProperties.class)
@ConditionalOnProperty(prefix = "crashscope", name = "enabled", matchIfMissing = true)
@EnableAspectJAutoProxy
public class CrashScopeAutoConfiguration {

    @Bean
    public HttpErrorSender httpErrorSender(CrashScopeProperties properties) {
        return new HttpErrorSender(properties);
    }

    @Bean
    public ExceptionCaptureAspect exceptionCaptureAspect(HttpErrorSender httpErrorSender, CrashScopeProperties properties) {
        return new ExceptionCaptureAspect(httpErrorSender, properties);
    }
}
