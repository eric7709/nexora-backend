package com.app.production.common;

import java.time.DateTimeException;
import java.time.MonthDay;

/** A birthday is a month and a day, never a year. Both are optional, but go together. */
public final class Birthday {
    private Birthday() {}

    public static void check(Integer month, Integer day) {
        if (month == null && day == null) return;
        if (month == null || day == null) {
            throw new BadRequestException("Choose both the birthday month and day, or neither");
        }
        try {
            MonthDay.of(month, day);
        } catch (DateTimeException e) {
            throw new BadRequestException("That birthday is not a real date");
        }
    }
}
