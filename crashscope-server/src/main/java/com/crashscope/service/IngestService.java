package com.crashscope.service;

import com.crashscope.dto.request.IngestPayload;
import com.crashscope.exception.AppException;
import com.crashscope.exception.ErrorCode;
import com.crashscope.model.Application;
import com.crashscope.model.ErrorEvent;
import com.crashscope.model.ErrorGroup;
import com.crashscope.repository.ApplicationRepository;
import com.crashscope.repository.ErrorEventRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IngestService {

    private final ApplicationRepository applicationRepository;
    private final ErrorEventRepository errorEventRepository;
    private final ErrorGroupingService errorGroupingService;
    private final AlertEvaluationService alertEvaluationService;
    private final WebSocketService webSocketService;
    private final ObjectMapper objectMapper;

    @Transactional
    public void ingestError(String dsnKey, IngestPayload payload) {
        Application application = applicationRepository.findByDsnKey(dsnKey)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHORIZED));
                
        if (!application.getIsActive()) {
            throw new AppException(ErrorCode.UNAUTHORIZED); // or another code for INACTIVE_APP
        }

        // Convert breadcrumbs
        List<Map<String, Object>> breadcrumbList = null;
        if (payload.getBreadcrumbs() != null) {
            breadcrumbList = payload.getBreadcrumbs().stream()
                .map(b -> objectMapper.convertValue(b, new TypeReference<Map<String, Object>>() {}))
                .collect(Collectors.toList());
        }

        ErrorEvent errorEvent = ErrorEvent.builder()
                .application(application)
                .exceptionType(payload.getExceptionType())
                .message(payload.getMessage())
                .stackTrace(payload.getStackTrace())
                .level(payload.getLevel() != null ? payload.getLevel() : "ERROR")
                .requestUrl(payload.getRequestUrl())
                .requestMethod(payload.getRequestMethod())
                .requestHeaders(payload.getRequestHeaders())
                .heapMemoryMb(payload.getHeapMemoryMb())
                .threadName(payload.getThreadName())
                .serverName(payload.getServerName())
                .appVersion(payload.getAppVersion())
                .breadcrumbs(breadcrumbList)
                .tags(payload.getTags())
                .isResolved(false)
                .isIgnored(false)
                .build();

        // 1. Group error
        ErrorGroup group = errorGroupingService.determineGroupHashAndUpsert(errorEvent, application);
        errorEvent.setGroupHash(group.getGroupHash());

        // 2. Save event
        ErrorEvent savedEvent = errorEventRepository.save(errorEvent);

        // 3. Evaluate Alerts
        alertEvaluationService.evaluateAlerts(application, group);

        // 4. Broadcast to WebSocket
        Map<String, Object> wsPayload = Map.of(
            "id", savedEvent.getId().toString(),
            "exceptionType", savedEvent.getExceptionType(),
            "message", savedEvent.getMessage() != null ? savedEvent.getMessage() : "",
            "level", savedEvent.getLevel(),
            "requestUrl", savedEvent.getRequestUrl() != null ? savedEvent.getRequestUrl() : "",
            "createdAt", savedEvent.getCreatedAt().toString()
        );
        webSocketService.broadcastNewError(application.getId(), wsPayload);
    }
}
