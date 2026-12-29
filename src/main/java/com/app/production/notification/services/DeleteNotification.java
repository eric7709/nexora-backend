package com.app.production.notification.services;

import com.app.production.common.NotFoundException;
import com.app.production.notification.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.app.production.staff.StaffRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteNotification {
    private final NotificationRepository notifications;
    private final StaffRepository staff;

    @Transactional
    public void delete(String email, Long id) {
        var e = notifications.findById(id).orElseThrow(() -> new NotFoundException("Notification not found"));
        var me = staff.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new NotFoundException("Staff not found"));
        if (!e.getRecipient().getId().equals(me.getId())) {
            throw new NotFoundException("Notification not found");
        }
        notifications.delete(e);
    }
}
