package com.example.appointment.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Feign client that calls notification-service via Eureka load balancing.
 */
@FeignClient(name = "notification-service", fallback = NotificationClient.NotificationClientFallback.class)
public interface NotificationClient {

    @PostMapping("/api/notifications/send")
    ResponseEntity<NotificationResponse> send(@RequestBody NotificationRequest request);

    // ── Inner DTOs ────────────────────────────────────────────────
    enum NotificationType { EMAIL, SMS, PUSH }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    class NotificationRequest {
        private String recipientName;
        private String recipientEmail;
        private String subject;
        private String message;
        private NotificationType type;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    class NotificationResponse {
        private boolean success;
        private String message;
        private String type;
        private String recipient;
        private String timestamp;
    }

    // ── Fallback: if notification-service is down, log & continue ─
    class NotificationClientFallback implements NotificationClient {
        @Override
        public ResponseEntity<NotificationResponse> send(NotificationRequest request) {
            // Appointment booking should NOT fail if notification is down
            // Log and return a degraded response
            System.err.println("[FALLBACK] Notification service unavailable. " +
                    "Could not notify: " + request.getRecipientEmail());
            return ResponseEntity.ok(
                NotificationResponse.builder()
                    .success(false)
                    .message("Notification service unavailable — notification skipped")
                    .recipient(request.getRecipientEmail())
                    .build()
            );
        }
    }
}
