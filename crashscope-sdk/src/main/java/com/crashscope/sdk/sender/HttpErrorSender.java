package com.crashscope.sdk.sender;

import com.crashscope.sdk.CrashScopeProperties;
import com.crashscope.sdk.model.ErrorPayload;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class HttpErrorSender {

    private static final Logger log = LoggerFactory.getLogger(HttpErrorSender.class);
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final CrashScopeProperties properties;
    private final OkHttpClient client;
    private final ObjectMapper objectMapper;

    public HttpErrorSender(CrashScopeProperties properties) {
        this.properties = properties;
        this.client = new OkHttpClient();
        this.objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    public void sendError(ErrorPayload payload) {
        if (!properties.isEnabled() || properties.getDsnKey() == null || properties.getDsnKey().isEmpty()) {
            return;
        }

        try {
            String jsonPayload = objectMapper.writeValueAsString(payload);
            String url = properties.getServerUrl() + "/api/v1/ingest/" + properties.getDsnKey();

            RequestBody body = RequestBody.create(jsonPayload, JSON);
            Request request = new Request.Builder()
                    .url(url)
                    .post(body)
                    .build();

            // Send asynchronously
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    log.error("CrashScope SDK failed to send error payload: {}", e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        log.error("CrashScope SDK received non-success response: {}", response.code());
                    }
                    response.close();
                }
            });
            
        } catch (Exception e) {
            log.error("CrashScope SDK error building payload", e);
        }
    }
}
