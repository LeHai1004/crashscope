package com.crashscope.service;

import com.crashscope.model.AlertRule;
import com.crashscope.model.Application;
import com.crashscope.model.ErrorGroup;
import com.crashscope.model.NotificationLog;
import com.crashscope.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;
    private final NotificationLogRepository notificationLogRepository;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${crashscope.telegram.bot-token:}")
    private String telegramBotToken;

    public void dispatchAlerts(AlertRule rule, ErrorGroup group, Application app) {
        List<String> channels = rule.getChannels();
        if (channels == null || channels.isEmpty()) return;

        String subject = String.format("[CrashScope Alert] %s - Project: %s", rule.getName(), app.getName());
        String text = String.format(
                "Alert '%s' triggered for Project '%s'.\n\n" +
                "Error: %s\n" +
                "Message: %s\n" +
                "Occurrences: %d\n\n" +
                "Please check the CrashScope Dashboard for details.",
                rule.getName(), app.getName(), group.getExceptionType(), group.getMessageSummary(), group.getOccurrenceCount()
        );

        for (String channel : channels) {
            try {
                if ("email".equalsIgnoreCase(channel)) {
                    sendEmail(app.getUser().getEmail(), subject, text);
                    logNotification(rule, app, "EMAIL", app.getUser().getEmail(), text, "SENT");
                } else if ("telegram".equalsIgnoreCase(channel)) {
                    sendTelegram(text);
                    logNotification(rule, app, "TELEGRAM", "Telegram Channel", text, "SENT");
                }
            } catch (Exception e) {
                log.error("Failed to send alert via {}: {}", channel, e.getMessage());
                logNotification(rule, app, channel.toUpperCase(), "Unknown", text, "FAILED");
            }
        }
    }

    private void sendEmail(String to, String subject, String text) {
        if (fromEmail == null || fromEmail.isEmpty()) {
            log.info("Mock Email Sent to {}: {}", to, subject);
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }

    private void sendTelegram(String text) {
        if (telegramBotToken == null || telegramBotToken.isEmpty()) {
            log.info("Mock Telegram Sent: {}", text);
            return;
        }
        // In a real scenario, you would have a configured chat ID as well
        // String url = "https://api.telegram.org/bot" + telegramBotToken + "/sendMessage?chat_id=YOUR_CHAT_ID&text=" + text;
        // new RestTemplate().getForObject(url, String.class);
        log.info("Telegram integration pending specific chat_id setup.");
    }

    private void logNotification(AlertRule rule, Application app, String channel, String recipient, String message, String status) {
        NotificationLog nLog = NotificationLog.builder()
                .application(app)
                .alertRule(rule)
                .channel(channel)
                .recipient(recipient)
                .message(message)
                .status(status)
                .build();
        notificationLogRepository.save(nLog);
    }
}
