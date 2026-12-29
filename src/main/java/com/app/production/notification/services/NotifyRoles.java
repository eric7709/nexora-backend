package com.app.production.notification.services;

import com.app.production.staff.StaffRepository;
import com.app.production.staff.enums.StaffRole;
import java.util.Arrays;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotifyRoles {
    private final StaffRepository staffRepository;
    private final SendNotification sendNotification;

    public void send(
        StaffRole[] roles,
        String title,
        String message,
        String referenceType,
        Long referenceId
    ) {
        // The MD (admin) hears about every step, whoever else the message is for.
        Stream.concat(Stream.of(StaffRole.MD), Arrays.stream(roles))
            .distinct()
            .flatMap(role -> staffRepository.findAllByRoleAndActiveTrue(role).stream())
            .distinct()
            .forEach(staff -> sendNotification.send(
                staff,
                title,
                message,
                referenceType,
                referenceId
            ));
    }
}
