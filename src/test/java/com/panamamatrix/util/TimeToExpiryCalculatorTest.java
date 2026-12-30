package com.panamamatrix.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TimeToExpiryCalculatorTest {

    private final TimeToExpiryCalculator calculator =
            new TimeToExpiryCalculator();

    @Test
    void shouldCalculateTimeToExpiry() {

        LocalDate expiryDate = LocalDate.now().plusDays(30);

        double result =
                calculator.calculateTimeToExpiry(expiryDate);

        assertEquals(30.0 / 365.0, result);
    }

    @Test
    void shouldRejectPastExpiryDate() {

        LocalDate expiryDate = LocalDate.now().minusDays(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateTimeToExpiry(expiryDate)
        );
    }

    @Test
    void shouldRejectNullExpiryDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateTimeToExpiry(null)
        );
    }
}