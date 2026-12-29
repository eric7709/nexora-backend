package com.app.production.notification.dto;

import java.time.LocalDateTime;

public record NotificationResponse(
    Long id,
    String title,
    String message,
    String referenceType,
    Long referenceId,
    String actionUrl,
    boolean read,
    LocalDateTime createdAt
) {
}
