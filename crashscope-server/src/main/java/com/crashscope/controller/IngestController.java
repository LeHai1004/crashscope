package com.crashscope.controller;

import com.crashscope.dto.request.IngestPayload;
import com.crashscope.dto.response.ApiResponse;
import com.crashscope.service.IngestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ingest")
@RequiredArgsConstructor
public class IngestController {

    private final IngestService ingestService;

    @PostMapping("/{dsnKey}")
    public ApiResponse<Void> ingestError(
            @PathVariable String dsnKey,
            @Valid @RequestBody IngestPayload payload) {
        
        ingestService.ingestError(dsnKey, payload);
        return ApiResponse.success(null, "Error ingested successfully");
    }
}
