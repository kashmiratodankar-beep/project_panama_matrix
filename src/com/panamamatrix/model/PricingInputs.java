package com.panamamatrix.model;

public class PricingInputs {
    private double marketPrice;
    private double volatility;
    private double riskFreeRate;
    private double timeToExpiry;

    public PricingInputs(double marketPrice, double volatility,
                         double riskFreeRate, double timeToExpiry) {

        if (!Double.isFinite(marketPrice) || marketPrice <= 0) {
            throw new IllegalArgumentException(
                    "Market price must be finite and greater than zero"
            );
        }

        if (!Double.isFinite(volatility) || volatility <= 0) {
            throw new IllegalArgumentException("Volatility must be finite and greater than zero");
        }
        if (!Double.isFinite(riskFreeRate)) {
            throw new IllegalArgumentException("Risk Free Rate must be finite");
        }
        if (!Double.isFinite(timeToExpiry) || timeToExpiry <= 0) {
            throw new IllegalArgumentException("Time to expiry must be finite and greater than zero");
        }
        this.marketPrice = marketPrice;
        this.volatility = volatility;
        this.riskFreeRate = riskFreeRate;
        this.timeToExpiry = timeToExpiry;
    }

    public double getMarketPrice() {
        return marketPrice;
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
}
