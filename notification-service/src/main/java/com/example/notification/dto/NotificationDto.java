package com.example.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class NotificationDto {

    public enum NotificationType {
        EMAIL, SMS, PUSH
    }

    // ── Send Notification Request ─────────────────────────────────
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SendRequest {

        @NotBlank(message = "Recipient name is required")
        private String recipientName;

        @NotBlank(message = "Recipient email is required")
        @Email(message = "Must be a valid email")
        private String recipientEmail;

        @NotBlank(message = "Subject is required")
        private String subject;

        @NotBlank(message = "Message body is required")
        private String message;

        @NotNull(message = "Notification type is required (EMAIL, SMS, PUSH)")
        private NotificationType type;
    }

    // ── Notification Response ─────────────────────────────────────
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class NotificationResponse {
        private boolean success;
        private String message;
        private String type;
        private String recipient;
        private String timestamp;
    }
}
