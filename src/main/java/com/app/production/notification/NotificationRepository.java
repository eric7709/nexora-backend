package com.app.production.notification;

import com.app.production.staff.Staff;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByRecipientOrderByCreatedAtDesc(Staff recipient, Pageable pageable);
    List<Notification> findAllByRecipient(Staff recipient);
    long countByRecipientAndReadFalse(Staff recipient);
    void deleteByRecipientAndReadTrue(Staff recipient);
}
