package com.app.production.notification.services;

import com.app.production.notification.Notification;
import com.app.production.notification.dto.NotificationResponse;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {
    public NotificationResponse response(Notification notification) {
        String actionUrl = notification.getActionUrl();
        if ((actionUrl == null || actionUrl.isBlank())
            && "PRODUCTION_ORDER".equalsIgnoreCase(notification.getReferenceType())
            && notification.getReferenceId() != null) {
            actionUrl = "/production-orders/" + notification.getReferenceId();
        }

        return new NotificationResponse(
            notification.getId(),
            notification.getTitle(),
            notification.getMessage(),
            notification.getReferenceType(),
            notification.getReferenceId(),
            actionUrl,
            notification.isRead(),
            notification.getCreatedAt()
        );
    }
}
