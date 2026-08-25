package com.crashscope.service;

import com.crashscope.model.AlertRule;
import com.crashscope.model.Application;
import com.crashscope.model.ErrorGroup;
import com.crashscope.repository.AlertRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertEvaluationService {

    private final AlertRuleRepository alertRuleRepository;
    private final NotificationService notificationService;

    public void evaluateAlerts(Application application, ErrorGroup errorGroup) {
        List<AlertRule> rules = alertRuleRepository.findByApplicationIdAndIsActiveTrue(application.getId());

        for (AlertRule rule : rules) {
            boolean shouldAlert = false;

            if ("ERROR_COUNT".equalsIgnoreCase(rule.getConditionType())) {
                if (errorGroup.getOccurrenceCount() >= rule.getThreshold()) {
                    // Quick check to avoid spamming alerts for every single occurrence above threshold
                    // In a production app, we would use Redis to throttle alerts per rule per group
                    if (errorGroup.getOccurrenceCount() == rule.getThreshold() || 
                        errorGroup.getOccurrenceCount() % (rule.getThreshold() * 10) == 0) {
                        shouldAlert = true;
                    }
                }
            } else if ("NEW_ERROR".equalsIgnoreCase(rule.getConditionType())) {
                if (errorGroup.getOccurrenceCount() == 1) {
                    shouldAlert = true;
                }
            }

            if (shouldAlert) {
                log.info("Triggering alert '{}' for application '{}'", rule.getName(), application.getName());
                notificationService.dispatchAlerts(rule, errorGroup, application);
            }
        }
    }
}
