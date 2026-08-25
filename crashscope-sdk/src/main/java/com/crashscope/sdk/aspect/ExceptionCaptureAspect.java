package com.crashscope.sdk.aspect;

import com.crashscope.sdk.CrashScopeProperties;
import com.crashscope.sdk.model.ErrorPayload;
import com.crashscope.sdk.sender.HttpErrorSender;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Instant;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@Aspect
public class ExceptionCaptureAspect {

    private final HttpErrorSender errorSender;
    private final CrashScopeProperties properties;

    public ExceptionCaptureAspect(HttpErrorSender errorSender, CrashScopeProperties properties) {
        this.errorSender = errorSender;
        this.properties = properties;
    }

    @AfterThrowing(pointcut = "within(@org.springframework.web.bind.annotation.RestController *) || within(@org.springframework.stereotype.Controller *) || within(@org.springframework.web.bind.annotation.RestControllerAdvice *)", throwing = "ex")
    public void captureException(Throwable ex) {
        if (!properties.isEnabled()) {
            return;
        }

        ErrorPayload.ErrorPayloadBuilder payloadBuilder = ErrorPayload.builder()
                .dsnKey(properties.getDsnKey())
                .exceptionType(ex.getClass().getName())
                .message(ex.getMessage())
                .stackTrace(getStackTraceAsString(ex))
                .level("ERROR")
                .threadName(Thread.currentThread().getName())
                .appVersion(properties.getAppVersion())
                .timestamp(Instant.now());

        try {
            payloadBuilder.serverName(InetAddress.getLocalHost().getHostName());
        } catch (UnknownHostException e) {
            payloadBuilder.serverName("unknown");
        }
        
        long heapMemoryMb = Runtime.getRuntime().totalMemory() / (1024 * 1024);
        payloadBuilder.heapMemoryMb(heapMemoryMb);
        
        Map<String, String> tags = new HashMap<>();
        tags.put("environment", properties.getEnvironment());
        payloadBuilder.tags(tags);

        // Try to get HTTP Request Info
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            payloadBuilder.requestUrl(request.getRequestURI());
            payloadBuilder.requestMethod(request.getMethod());
            
            Map<String, String> headers = new HashMap<>();
            Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames != null && headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                headers.put(headerName, request.getHeader(headerName));
            }
            payloadBuilder.requestHeaders(headers);
        }

        errorSender.sendError(payloadBuilder.build());
    }

    private String getStackTraceAsString(Throwable ex) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        ex.printStackTrace(pw);
        return sw.toString();
    }
}
