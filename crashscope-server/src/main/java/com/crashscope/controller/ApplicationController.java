package com.crashscope.controller;

import com.crashscope.dto.request.CreateAppRequest;
import com.crashscope.dto.response.ApiResponse;
import com.crashscope.dto.response.AppResponse;
import com.crashscope.security.UserDetailsImpl;
import com.crashscope.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/apps")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    public ApiResponse<AppResponse> createApp(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody CreateAppRequest request) {
        AppResponse response = applicationService.createApplication(userDetails.getUser(), request);
        return ApiResponse.success(response, "Tạo ứng dụng thành công");
    }

    @GetMapping
    public ApiResponse<List<AppResponse>> getApps(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<AppResponse> apps = applicationService.getUserApplications(userDetails.getUser());
        return ApiResponse.success(apps);
    }

    @GetMapping("/{id}")
    public ApiResponse<AppResponse> getApp(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable UUID id) {
        return ApiResponse.success(applicationService.getApplication(userDetails.getUser(), id));
    }
}
