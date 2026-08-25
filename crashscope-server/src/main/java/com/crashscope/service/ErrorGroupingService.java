package com.crashscope.service;

import com.crashscope.model.Application;
import com.crashscope.model.ErrorEvent;
import com.crashscope.model.ErrorGroup;
import com.crashscope.repository.ErrorGroupRepository;
import com.crashscope.util.HashUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ErrorGroupingService {
    
    private final ErrorGroupRepository errorGroupRepository;

    @Transactional
    @CacheEvict(value = "groups", key = "#application.id")
    public ErrorGroup determineGroupHashAndUpsert(ErrorEvent errorEvent, Application application) {
        String groupHash = HashUtil.generateGroupHash(errorEvent.getExceptionType(), errorEvent.getStackTrace());
        
        Optional<ErrorGroup> existingGroup = errorGroupRepository.findByGroupHashAndApplicationId(groupHash, application.getId());
        
        if (existingGroup.isPresent()) {
            ErrorGroup group = existingGroup.get();
            group.setOccurrenceCount(group.getOccurrenceCount() + 1);
            // Optionally logic for affectedUsers can go here if we tracked unique users
            return errorGroupRepository.save(group);
        } else {
            String summary = errorEvent.getMessage();
            if (summary != null && summary.length() > 255) {
                summary = summary.substring(0, 252) + "...";
            }
            
            ErrorGroup newGroup = ErrorGroup.builder()
                    .application(application)
                    .groupHash(groupHash)
                    .exceptionType(errorEvent.getExceptionType())
                    .messageSummary(summary)
                    .level(errorEvent.getLevel())
                    .occurrenceCount(1)
                    .affectedUsers(1)
                    .isResolved(false)
                    .isIgnored(false)
                    .build();
            return errorGroupRepository.save(newGroup);
        }
    }
}
