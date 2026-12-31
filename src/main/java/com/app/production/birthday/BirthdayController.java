package com.app.production.birthday;

import com.app.production.customer.CustomerRepository;
import com.app.production.staff.Staff;
import com.app.production.staff.StaffRepository;
import java.security.Principal;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Staff and customer birthdays in the next 7 days, for the MD's dashboard. */
@RestController
@RequestMapping("/api/birthdays")
@RequiredArgsConstructor
public class BirthdayController {
    private final StaffRepository staff;
    private final CustomerRepository customers;

    public record Upcoming(String key, String name, String type, LocalDate date, long daysLeft) {}

    @GetMapping("/upcoming")
    @PreAuthorize("hasRole('MD')")
    public List<Upcoming> upcoming(Principal me) {
        LocalDate today = LocalDate.now(ZoneId.of("Africa/Lagos"));
        List<Upcoming> found = new ArrayList<>();
        staff.findAll().stream()
            .filter(Staff::isActive)
            .filter(s -> !s.getEmail().equalsIgnoreCase(me.getName()))
            .forEach(s -> add(found, "staff", s.getId(), s.getFullName(), s.getBirthMonth(), s.getBirthDay(), today));
        customers.findAll()
            .forEach(c -> add(found, "customer", c.getId(), c.getFullName(), c.getBirthMonth(), c.getBirthDay(), today));
        found.sort(Comparator.comparing(Upcoming::date));
        return found;
    }

    private static void add(List<Upcoming> found, String type, Long id, String name,
                            Integer month, Integer day, LocalDate today) {
        if (month == null || day == null) return;
        MonthDay birthday = MonthDay.of(month, day);
        LocalDate next = birthday.atYear(today.getYear());
        if (next.isBefore(today)) next = birthday.atYear(today.getYear() + 1);
        long days = ChronoUnit.DAYS.between(today, next);
        if (days <= 7) found.add(new Upcoming(type + "-" + id + "-" + next, name, type, next, days));
    }
}
