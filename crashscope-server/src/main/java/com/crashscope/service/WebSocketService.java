package com.crashscope.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WebSocketService {
    
    private final SimpMessagingTemplate messagingTemplate;
    
    public void broadcastNewError(UUID appId, Object errorData) {
        messagingTemplate.convertAndSend("/topic/errors/" + appId.toString(), Map.of(
            "type", "NEW_ERROR",
            "data", errorData
        ));
    }
}
