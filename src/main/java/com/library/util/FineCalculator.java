package com.library.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Constants and helper calculations for loan durations, overdue days, and fines.
 */
public final class FineCalculator {
    public static final int DEFAULT_LOAN_DAYS = 14;
    public static final double FINE_PER_DAY = 5.0; // Rs. 5 per overdue day
    public static final int REMINDER_DAYS_BEFORE_DUE = 2;

    private FineCalculator() {}

    /**
     * Returns the number of overdue days between dueDate and referenceDate (0 if not overdue).
     */
    public static long getOverdueDays(LocalDate dueDate, LocalDate referenceDate) {
        if (dueDate == null || referenceDate == null) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(dueDate, referenceDate);
        return Math.max(0, days);
    }

    /**
     * Calculates the fine amount for a given due date and return/current date.
     */
    public static double calculateFine(LocalDate dueDate, LocalDate referenceDate) {
        return getOverdueDays(dueDate, referenceDate) * FINE_PER_DAY;
    }

    /**
     * Returns true if an active loan is due today or within REMINDER_DAYS_BEFORE_DUE days.
     */
    public static boolean isDueSoon(LocalDate dueDate, LocalDate today) {
        if (dueDate == null || today == null) {
            return false;
        }
        long daysUntilDue = ChronoUnit.DAYS.between(today, dueDate);
        return daysUntilDue >= 0 && daysUntilDue <= REMINDER_DAYS_BEFORE_DUE;
    }
}
