package com.gila.notification.controller;

import com.gila.notification.domain.NotificationLog;
import com.gila.notification.dto.LogResponse;
import com.gila.notification.dto.MessageRequest;
import com.gila.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/messages")
    public ResponseEntity<String> sendMessage(@Valid @RequestBody MessageRequest request) {
        notificationService.sendNotification(request.getCategory(), request.getMessage());
        return ResponseEntity.ok("Notification process triggered.");
    }

    @GetMapping("/logs")
    public ResponseEntity<List<LogResponse>> getLogs() {
        List<NotificationLog> logs = notificationService.getAllLogs();
        List<LogResponse> response = logs.stream()
                .map(LogResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
}
