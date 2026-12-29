package com.app.production.notification.services;

import com.app.production.common.NotFoundException;
import com.app.production.notification.NotificationRepository;
import com.app.production.staff.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MarkAllNotificationsRead {
    private final StaffRepository staffRepository;
    private final NotificationRepository notificationRepository;

    @Transactional
    public void mark(String email) {
        var staff = staffRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new NotFoundException("Staff account not found"));
        notificationRepository.findAllByRecipient(staff)
            .forEach(notification -> notification.setRead(true));
    }
}
