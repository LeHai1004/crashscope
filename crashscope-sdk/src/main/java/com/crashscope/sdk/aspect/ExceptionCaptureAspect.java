package com.crashscope.sdk.aspect;

import com.crashscope.sdk.CrashScopeProperties;
import com.crashscope.sdk.model.Breadcrumb;
import com.crashscope.sdk.model.ErrorPayload;
import com.crashscope.sdk.sender.HttpErrorSender;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.Instant;
import java.util.*;

@Aspect
@Slf4j
@RequiredArgsConstructor
public class ExceptionCaptureAspect {

    private final HttpErrorSender httpErrorSender;
    private final CrashScopeProperties properties;

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *) || within(@org.springframework.stereotype.Controller *)")
    public void controllerPointcut() {}

    @AfterThrowing(pointcut = "controllerPointcut()", throwing = "ex")
    public void captureException(JoinPoint joinPoint, Throwable ex) {
        if (!properties.isEnabled()) {
            return;
        }

        HttpServletRequest request = null;
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                request = attributes.getRequest();
            }
        } catch (Exception ignored) {}

        ErrorPayload payload = buildPayload(joinPoint, ex, request);
        httpErrorSender.sendError(payload);
    }

    private ErrorPayload buildPayload(JoinPoint joinPoint, Throwable ex, HttpServletRequest request) {
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter(sw));
        String stackTrace = sw.toString();

        Map<String, String> headers = new HashMap<>();
        String method = "UNKNOWN";
        String url = "UNKNOWN";

        if (request != null) {
            method = request.getMethod();
            url = request.getRequestURI();
            Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                headers.put(headerName, request.getHeader(headerName));
            }
        }

        List<Breadcrumb> breadcrumbs = new ArrayList<>();
        breadcrumbs.add(Breadcrumb.builder()
                .step(joinPoint.getSignature().toShortString())
                .timestamp(Instant.now())
                .data("Exception thrown: " + ex.getMessage())
                .build());

        long heapSize = Runtime.getRuntime().totalMemory();
        long heapMemoryMb = heapSize / (1024 * 1024);

        Map<String, String> tags = new HashMap<>();
        tags.put("environment", properties.getEnvironment());

        return ErrorPayload.builder()
                .exceptionType(ex.getClass().getName())
                .message(ex.getMessage() != null ? ex.getMessage() : "No message")
                .stackTrace(stackTrace)
                .level("ERROR")
                .requestUrl(url)
                .requestMethod(method)
                .requestHeaders(headers)
                .heapMemoryMb(heapMemoryMb)
                .threadName(Thread.currentThread().getName())
                .serverName(System.getenv("COMPUTERNAME") != null ? System.getenv("COMPUTERNAME") : "unknown")
                .appVersion("1.0.0")
                .breadcrumbs(breadcrumbs)
                .tags(tags)
                .timestamp(Instant.now())
                .build();
    }
}
