package com.app.production.notification.services;

import com.app.production.common.NotFoundException;
import com.app.production.notification.NotificationRepository;
import com.app.production.notification.dto.NotificationResponse;
import com.app.production.staff.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetMyNotifications {
    private final StaffRepository staffRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationMapper mapper;

    public Page<NotificationResponse> get(String email, int page, int limit) {
        var staff = staffRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new NotFoundException("Staff account not found"));
        int safePage = Math.max(page, 0);
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        return notificationRepository.findByRecipientOrderByCreatedAtDesc(
            staff,
            PageRequest.of(safePage, safeLimit, Sort.by(Sort.Direction.DESC, "createdAt"))
        ).map(mapper::response);
    }
}
