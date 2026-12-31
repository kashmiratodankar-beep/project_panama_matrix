package com.panamamatrix.model;

//Reviewed
public class PricingInputs {
    private final double underlyingPrice;
    private final double volatility;
    private final double riskFreeRate;
    private final double timeToExpiry;

    public PricingInputs(double underlyingPrice, double volatility,
                         double riskFreeRate, double timeToExpiry) {

        if (!Double.isFinite(underlyingPrice) || underlyingPrice <= 0) {
            throw new IllegalArgumentException(
                    "Market price must be finite and greater than zero"
            );
        }

        if (!Double.isFinite(volatility) || volatility <= 0) {
            throw new IllegalArgumentException(
                    "Volatility must be finite and greater than zero"
            );
        }
        if (!Double.isFinite(riskFreeRate)) {
            throw new IllegalArgumentException(
                    "Risk Free Rate must be finite"
            );
        }
        if (!Double.isFinite(timeToExpiry) || timeToExpiry <= 0) {
            throw new IllegalArgumentException(
                    "Time to expiry must be finite and greater than zero"
            );
        }
        this.underlyingPrice = underlyingPrice;
        this.volatility = volatility;
        this.riskFreeRate = riskFreeRate;
        this.timeToExpiry = timeToExpiry;
    }

    public double getUnderlyingPrice() {
        return underlyingPrice;
    }

    public double getVolatility() {
        return volatility;
    }

    public double getRiskFreeRate() {
        return riskFreeRate;
    }

    public double getTimeToExpiry() {
        return timeToExpiry;
    }
    // Fields are final to prevent reassignment after initialization.
// No setters are provided, making PricingInputs immutable.
}
