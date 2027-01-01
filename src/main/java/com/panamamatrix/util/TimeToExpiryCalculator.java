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

        return daysRemaining / 365.0;   //due to decimal value
    }
}
