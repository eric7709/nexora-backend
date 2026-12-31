package com.app.production.birthday;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BirthdayReminderLogRepository extends JpaRepository<BirthdayReminderLog, LocalDate> {}
