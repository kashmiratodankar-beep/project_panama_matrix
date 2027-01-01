package com.panamamatrix.model;

import java.time.LocalDate;

public record PricingRequest(
        double underlyingPrice,
        double strikePrice,
        double volatility,
        double riskFreeRate,
        LocalDate expiryDate
) {

    public PricingRequest {
        if (!Double.isFinite(underlyingPrice) || underlyingPrice <= 0) {
            throw new IllegalArgumentException(
                    "Underlying price must be greater than zero"
            );
        }

        if (!Double.isFinite(strikePrice) || strikePrice <= 0) {
            throw new IllegalArgumentException(
                    "Strike price must be greater than zero"
            );
        }

        if (!Double.isFinite(volatility) || volatility <= 0) {
            throw new IllegalArgumentException(
                    "Volatility must be greater than zero"
            );
        }

        if (!Double.isFinite(riskFreeRate)) {
            throw new IllegalArgumentException(
                    "Risk-free rate must be finite"
            );
        }

        if (expiryDate == null || !expiryDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Expiry date must be in the future"
            );
        }
    }
}