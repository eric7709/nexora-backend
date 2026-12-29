package com.app.production.notification.services;

import com.app.production.common.NotFoundException;
import com.app.production.notification.NotificationRepository;
import com.app.production.notification.dto.NotificationResponse;
import com.app.production.staff.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MarkNotificationRead {
    private final StaffRepository staffRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationMapper mapper;

    @Transactional
    public NotificationResponse mark(String email, Long notificationId) {
        var staff = staffRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new NotFoundException("Staff account not found"));
        var notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new NotFoundException("Notification not found"));
        if (!notification.getRecipient().getId().equals(staff.getId())) {
            throw new NotFoundException("Notification not found");
        }
        notification.setRead(true);
        return mapper.response(notificationRepository.save(notification));
    }
}
