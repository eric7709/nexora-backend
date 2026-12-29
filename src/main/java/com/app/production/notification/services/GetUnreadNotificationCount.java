package com.app.production.notification.services;

import com.app.production.common.NotFoundException;
import com.app.production.notification.NotificationRepository;
import com.app.production.staff.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetUnreadNotificationCount {
    private final StaffRepository staffRepository;
    private final NotificationRepository notificationRepository;

    public long get(String email) {
        var staff = staffRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new NotFoundException("Staff account not found"));
        return notificationRepository.countByRecipientAndReadFalse(staff);
    }
}
