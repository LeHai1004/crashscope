package com.crashscope.service;

import com.crashscope.dto.request.CreateAppRequest;
import com.crashscope.dto.response.AppResponse;
import com.crashscope.exception.AppException;
import com.crashscope.exception.ErrorCode;
import com.crashscope.model.Application;
import com.crashscope.model.User;
import com.crashscope.repository.ApplicationRepository;
import com.crashscope.util.DsnKeyGenerator;
import com.crashscope.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    public AppResponse createApplication(User user, CreateAppRequest request) {
        String slug = SlugUtil.toSlug(request.getName());
        if (applicationRepository.existsBySlug(slug)) {
            slug = slug + "-" + UUID.randomUUID().toString().substring(0, 8);
        }

        Application application = Application.builder()
                .user(user)
                .name(request.getName())
                .slug(slug)
                .dsnKey(DsnKeyGenerator.generateDsnKey())
                .platform(request.getPlatform())
                .environment(request.getEnvironment())
                .isActive(true)
                .build();

        application = applicationRepository.save(application);
        return mapToResponse(application);
    }

    public List<AppResponse> getUserApplications(User user) {
        return applicationRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public AppResponse getApplication(User user, UUID id) {
        Application application = applicationRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_KEY)); // or APP_NOT_FOUND if added
        return mapToResponse(application);
    }

    private AppResponse mapToResponse(Application application) {
        return AppResponse.builder()
                .id(application.getId())
                .name(application.getName())
                .slug(application.getSlug())
                .dsnKey(application.getDsnKey())
                .platform(application.getPlatform())
                .environment(application.getEnvironment())
                .isActive(application.getIsActive())
                .createdAt(application.getCreatedAt())
                .build();
    }
}
