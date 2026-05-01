package com.example.notification.controller;

import com.example.notification.dto.NotificationDto;
import com.example.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * POST /api/notifications/send
     * Send a notification (EMAIL, SMS, or PUSH).
     * Gateway exposes as: POST /notification/api/notifications/send
     */
    @PostMapping("/send")
    public ResponseEntity<NotificationDto.NotificationResponse> send(
            @Valid @RequestBody NotificationDto.SendRequest request) {
        log.info("Notification request: type={}, to={}", request.getType(), request.getRecipientEmail());
        NotificationDto.NotificationResponse response = notificationService.send(request);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/notifications/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "notification-service"));
    }
}
