package com.app.production.notification;

import org.springframework.web.bind.annotation.DeleteMapping;
import com.app.production.notification.services.DeleteNotification;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.app.production.notification.dto.NotificationResponse;
import com.app.production.notification.services.GetMyNotifications;
import com.app.production.notification.services.GetUnreadNotificationCount;
import com.app.production.notification.services.MarkAllNotificationsRead;
import com.app.production.notification.services.MarkNotificationRead;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final DeleteNotification remover;
    private final GetMyNotifications getMyNotifications;
    private final GetUnreadNotificationCount getUnreadCount;
    private final MarkNotificationRead markRead;
    private final MarkAllNotificationsRead markAllRead;

    @GetMapping
    public Page<NotificationResponse> get(
        Principal principal,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int limit
    ) {
        return getMyNotifications.get(principal.getName(), page, limit);
    }

    @GetMapping("/unread-count")
    public long unreadCount(Principal principal) {
        return getUnreadCount.get(principal.getName());
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(Principal principal, @PathVariable Long id) {
        return markRead.mark(principal.getName(), id);
    }

    @PatchMapping("/read-all")
    public void markAllRead(Principal principal) {
        markAllRead.mark(principal.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal principal, @PathVariable Long id) {
        remover.delete(principal.getName(), id);
    }
}
