package com.panamamatrix.pricing;

import com.panamamatrix.model.OptionType;

import java.util.Random;

public class MonteCarloSimulator {
    private final Random random = new Random(42);

//        Every time generateRandomShock() runs, it generates a new Z.

    //    Then simulateStockPrice() uses that Z in the GBM formula to calculate one possible future price.
    private double generateRandomShock() {
        double gaussian = random.nextGaussian();
        return gaussian;
    }

    private double simulateStockPrice(double stockPrice, double riskFreeRate, double volatility, double timeToExpiry) {
        double rValue1 = (riskFreeRate - (0.5 * (volatility * volatility))) * timeToExpiry;
        double rValue2 = volatility * Math.sqrt(timeToExpiry) * generateRandomShock();
        double finalValue = stockPrice * (Math.exp(rValue1 + rValue2));
        return finalValue;
    }

    private double calculatePayoff(double stockPrice, double strikePrice, OptionType option) {
        double payoff;
        if (option == OptionType.Call) {
            payoff = Math.max(stockPrice - strikePrice, 0);
        } else if (option == OptionType.Put) {
            payoff = Math.max(strikePrice - stockPrice, 0);
        } else {
            throw new IllegalArgumentException("Invalid option type");
        }
        return payoff;
    }
}
