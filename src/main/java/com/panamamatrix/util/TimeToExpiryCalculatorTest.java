package com.panamamatrix.util;

import java.time.LocalDate;

public class TimeToExpiryCalculatorTest {

    public static void main(String[] args) {

        TimeToExpiryCalculator calculator =
                new TimeToExpiryCalculator();

        testPastExpiryDate(calculator);
        testNullExpiryDate(calculator);
    }

    public static void testPastExpiryDate(
            TimeToExpiryCalculator calculator) {

        try {
            calculator.calculateTimeToExpiry(
                    LocalDate.now().minusDays(5)
            );

            System.out.println("TEST FAILED");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST PASSED: " + e.getMessage());
        }
    }

    public static void testNullExpiryDate(
            TimeToExpiryCalculator calculator) {

        try {
            calculator.calculateTimeToExpiry(null);

            System.out.println("TEST FAILED");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST PASSED: " + e.getMessage());
        }
    }
}