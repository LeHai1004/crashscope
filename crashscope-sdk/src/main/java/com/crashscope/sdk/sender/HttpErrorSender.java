package com.crashscope.sdk.sender;

import com.crashscope.sdk.CrashScopeProperties;
import com.crashscope.sdk.model.ErrorPayload;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class HttpErrorSender {

    private final CrashScopeProperties properties;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final ExecutorService executorService;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public HttpErrorSender(CrashScopeProperties properties) {
        this.properties = properties;
        this.httpClient = new OkHttpClient();
        this.objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        this.executorService = Executors.newSingleThreadExecutor();
    }

    public void sendError(ErrorPayload payload) {
        if (!properties.isEnabled() || properties.getDsnKey() == null) {
            return;
        }

        payload.setDsnKey(properties.getDsnKey());

        executorService.submit(() -> {
            try {
                String json = objectMapper.writeValueAsString(payload);
                String url = properties.getServerUrl() + "/api/v1/ingest/" + properties.getDsnKey();
                
                RequestBody body = RequestBody.create(json, JSON);
                Request request = new Request.Builder()
                        .url(url)
                        .post(body)
                        .build();

                try (Response response = httpClient.newCall(request).execute()) {
                    if (!response.isSuccessful()) {
                        log.warn("Failed to send error to CrashScope. Server responded with: {}", response.code());
                    }
                }
            } catch (IOException e) {
                log.warn("Failed to send error to CrashScope: {}", e.getMessage());
            }
        });
    }
}
