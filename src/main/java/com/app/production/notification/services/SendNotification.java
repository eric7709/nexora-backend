package com.app.production.notification.services;

import com.app.production.notification.Notification;
import com.app.production.notification.NotificationRepository;
import com.app.production.staff.Staff;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SendNotification {
    private final NotificationRepository repository;

    public Notification send(
        Staff recipient,
        String title,
        String message,
        String referenceType,
        Long referenceId
    ) {
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReferenceType(referenceType);
        notification.setReferenceId(referenceId);
        if (referenceId != null && referenceType != null) {
            String path = switch (referenceType.toUpperCase()) {
                case "PRODUCTION_ORDER" -> "/production-orders/";
                case "BATCH" -> "/batches/";
                case "BOM" -> "/bills-of-materials/";
                case "PURCHASE" -> "/purchases/";
                default -> null;
            };
            if (path != null) {
                notification.setActionUrl(path + referenceId);
            }
        }
        return repository.save(notification);
    }
}
