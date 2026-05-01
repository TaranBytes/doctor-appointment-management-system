package com.example.notification.service;

import com.example.notification.dto.NotificationDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class NotificationService {

    private static final String DIVIDER = "═".repeat(60);
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Simulates sending a notification.
     * In production, this would integrate with SendGrid, Twilio, Firebase, etc.
     * For now, it prints a formatted message to the console.
     */
    public NotificationDto.NotificationResponse send(NotificationDto.SendRequest request) {
        String timestamp = LocalDateTime.now().format(FORMATTER);

        switch (request.getType()) {
            case EMAIL -> sendEmail(request, timestamp);
            case SMS   -> sendSms(request, timestamp);
            case PUSH  -> sendPush(request, timestamp);
        }

        return NotificationDto.NotificationResponse.builder()
                .success(true)
                .message("Notification sent successfully via " + request.getType())
                .type(request.getType().name())
                .recipient(request.getRecipientEmail())
                .timestamp(timestamp)
                .build();
    }

    // ── Simulate EMAIL ────────────────────────────────────────────
    private void sendEmail(NotificationDto.SendRequest req, String timestamp) {
        log.info("\n{}", DIVIDER);
        log.info("📧  SIMULATED EMAIL NOTIFICATION");
        log.info(DIVIDER);
        log.info("  To      : {} <{}>", req.getRecipientName(), req.getRecipientEmail());
        log.info("  Subject : {}", req.getSubject());
        log.info("  Time    : {}", timestamp);
        log.info("  Body    :");
        log.info("  ─────────────────────────────────────────────");
        log.info("  {}", req.getMessage());
        log.info("{}\n", DIVIDER);
    }

    // ── Simulate SMS ──────────────────────────────────────────────
    private void sendSms(NotificationDto.SendRequest req, String timestamp) {
        log.info("\n{}", DIVIDER);
        log.info("📱  SIMULATED SMS NOTIFICATION");
        log.info(DIVIDER);
        log.info("  To      : {}", req.getRecipientEmail());
        log.info("  Time    : {}", timestamp);
        log.info("  Message : {}", req.getMessage());
        log.info("{}\n", DIVIDER);
    }

    // ── Simulate PUSH ─────────────────────────────────────────────
    private void sendPush(NotificationDto.SendRequest req, String timestamp) {
        log.info("\n{}", DIVIDER);
        log.info("🔔  SIMULATED PUSH NOTIFICATION");
        log.info(DIVIDER);
        log.info("  To      : {}", req.getRecipientName());
        log.info("  Title   : {}", req.getSubject());
        log.info("  Time    : {}", timestamp);
        log.info("  Body    : {}", req.getMessage());
        log.info("{}\n", DIVIDER);
    }
}
