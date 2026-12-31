package com.app.production.birthday;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** One row per day the reminder went out, so a restart cannot send it twice. */
@Entity
@Table(name = "birthday_reminder_log")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BirthdayReminderLog {
    @Id
    private LocalDate sentOn;
}
