package com.panamamatrix.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TimeToExpiryCalculator {

    public double calculateTimeToExpiry(LocalDate expiryDate) {

        if (expiryDate == null) {
            throw new IllegalArgumentException(
                    "Expiry date cannot be null"
            );
        }

        LocalDate today = LocalDate.now();

        long daysRemaining = ChronoUnit.DAYS.between(today, expiryDate);

        if (daysRemaining <= 0) {
            throw new IllegalArgumentException(
                    "Expiry date must be in the future"
            );
        }

        return daysRemaining / 365.0;
    }

    /**
     * Returns the number of calendar days remaining until option expiry.
     */
    public long calculateDaysRemaining(LocalDate expiryDate) {

        if (expiryDate == null) {
            throw new IllegalArgumentException(
                    "Expiry date cannot be null"
            );
        }

        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }
}
