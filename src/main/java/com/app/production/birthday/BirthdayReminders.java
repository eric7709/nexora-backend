package com.app.production.birthday;

import com.app.production.customer.CustomerRepository;
import com.app.production.staff.Staff;
import com.app.production.staff.StaffRepository;
import com.app.production.staff.enums.StaffRole;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Emails 7 days before, 3 days before, and on each birthday. All active staff hear about
 * staff birthdays; only the MD, operations and accountants hear about customers.
 */
@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class BirthdayReminders {
    private static final int[] DAYS_BEFORE = {0, 3, 7};
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.ENGLISH);

    private static final Set<StaffRole> TOLD_ABOUT_CUSTOMERS =
        Set.of(StaffRole.MD, StaffRole.OPERATIONS, StaffRole.ACCOUNTANT);

    private final StaffRepository staff;
    private final CustomerRepository customers;
    private final BirthdayReminderLogRepository sentLog;
    private final JavaMailSender mail;

    @Value("${spring.mail.username:}")
    private String sender;

    /** staffId is null for a customer. */
    private record Person(Long staffId, String name, Integer month, Integer day) {}

    /** 8am Lagos time, then hourly until 8pm in case the server was down or the mail failed. */
    @Scheduled(cron = "0 0 8-20 * * *", zone = "Africa/Lagos")
    public void send() {
        LocalDate today = LocalDate.now(ZoneId.of("Africa/Lagos"));
        if (sentLog.existsById(today)) return;

        List<Staff> team = staff.findAll().stream().filter(Staff::isActive).toList();
        List<Person> people = new ArrayList<>();
        team.forEach(s -> people.add(new Person(s.getId(), s.getFullName(), s.getBirthMonth(), s.getBirthDay())));
        customers.findAll().forEach(c -> people.add(new Person(null, c.getFullName(), c.getBirthMonth(), c.getBirthDay())));

        boolean due = people.stream().anyMatch(p -> !lines(List.of(p), today, null).isEmpty());
        if (!due) return;
        if (sender.isBlank()) {
            log.warn("Birthday reminders not sent: MAIL_USERNAME is not set");
            return;
        }

        boolean sent = false;
        for (Staff member : team) {
            // Nobody is reminded about their own birthday.
            boolean customersToo = TOLD_ABOUT_CUSTOMERS.contains(member.getRole());
            List<Person> visible = people.stream().filter(p -> customersToo || p.staffId() != null).toList();
            List<String> lines = lines(visible, today, member.getId());
            if (lines.isEmpty()) continue;
            var message = new SimpleMailMessage();
            message.setFrom(sender);
            message.setTo(member.getEmail());
            message.setSubject("Birthday reminder");
            message.setText("Hello " + member.getFullName() + ",\n\n" + String.join("\n", lines) + "\n");
            try {
                mail.send(message);
                sent = true;
            } catch (MailException e) {
                log.warn("Birthday reminder to staff {} failed: {}", member.getId(), e.getMessage());
            }
        }
        if (sent) sentLog.save(new BirthdayReminderLog(today));
    }

    private static List<String> lines(List<Person> people, LocalDate today, Long recipient) {
        List<String> lines = new ArrayList<>();
        for (int days : DAYS_BEFORE) {
            LocalDate date = today.plusDays(days);
            for (Person p : people) {
                if (p.month() == null || p.day() == null || (recipient != null && recipient.equals(p.staffId()))) continue;
                // atYear turns 29 February into 28 February outside leap years.
                if (!MonthDay.of(p.month(), p.day()).atYear(date.getYear()).equals(date)) continue;
                String when = days == 0 ? "today" : "in " + days + " days, on " + DATE.format(date);
                lines.add(p.name() + " (" + (p.staffId() == null ? "customer" : "staff") + ") has a birthday " + when + ".");
            }
        }
        return lines;
    }
}
