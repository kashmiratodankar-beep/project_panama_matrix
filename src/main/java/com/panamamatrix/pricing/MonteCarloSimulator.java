package com.panamamatrix.pricing;

import com.panamamatrix.model.OptionType;
import com.panamamatrix.model.MonteCarloResult;

import java.util.Random;

public class MonteCarloSimulator {
    //so they produce the same pseudorandom sequence.
    private final Random random = new Random(42);

    //        Every time generateRandomShock() runs, it generates a new Z.
//        Then simulateStockPrice() uses that Z in the GBM formula to calculate one possible future price.
    private double generateRandomShock() {
        return random.nextGaussian();
    }

    private double simulateStockPrice(double stockPrice, double riskFreeRate, double volatility, double timeToExpiry) {
//        drift component
        double drift = (riskFreeRate - (0.5 * (volatility * volatility))) * timeToExpiry;
//        random component
        double randomMovement = volatility * Math.sqrt(timeToExpiry) * generateRandomShock();
        double simulatedStockPrice = stockPrice * (Math.exp(drift + randomMovement));
        return simulatedStockPrice;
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

    //    Changing the access modifier for the Main method to call
//    Previously, the method returned one double (option price). Now it needs to return object
    public MonteCarloResult simulateOptionPrice(double stockPrice, double strikePrice, double riskFreeRate, double volatility,
                                                double timeToExpiry, OptionType option, int simulations) {
//        Validating the simulation count
//        Require atleast 2 simulations
        if (simulations < 2) {
            throw new IllegalArgumentException("At least two simulations are required");
        }

        if (!Double.isFinite(stockPrice) || stockPrice <= 0) {
            throw new IllegalArgumentException("Stock price must be finite and greater than zero");
        }

        if (!Double.isFinite(strikePrice) || strikePrice <= 0) {
            throw new IllegalArgumentException("Strike price must be finite and greater than zero");
        }

        if (!Double.isFinite(riskFreeRate)) {
            throw new IllegalArgumentException("Risk-free rate must be finite");
        }

        if (!Double.isFinite(volatility) || volatility <= 0) {
            throw new IllegalArgumentException("Volatility must be finite and greater than zero");
        }

        if (!Double.isFinite(timeToExpiry) || timeToExpiry <= 0) {
            throw new IllegalArgumentException("Time to expiry must be finite and greater than zero");
        }

        if (option == null) {
            throw new IllegalArgumentException("Option type cannot be null");
        }

        double totalPayoff = 0.0;
        double[] discountedPayoffs = new double[simulations];   //  This creates an array with one space for every simulation.

        for (int i = 0; i < simulations; i++) {
            double simulatedPrice = simulateStockPrice(stockPrice, riskFreeRate, volatility, timeToExpiry);
            double payoff = calculatePayoff(simulatedPrice, strikePrice, option);

            double discountedPayoff = payoff * Math.exp(-riskFreeRate * timeToExpiry);  //Is today's value after discounting
            discountedPayoffs[i] = discountedPayoff;
//            totalPayoff should contain only discounted prices
            totalPayoff += discountedPayoff;
        }
        // we have already discounted the individual payoff before so we are not multiplying tht discount here.
        double optionPrice = totalPayoff / simulations;     //This is the average of the simulations

        double sumSquaredDifferences = 0.0;
        for (int i = 0; i < simulations; i++) {
            double difference = discountedPayoffs[i] - optionPrice;
            double squaredDifference = difference * difference;

            sumSquaredDifferences += squaredDifference;
        }

        double variance = sumSquaredDifferences / (simulations - 1);    //Bessel's correction
        double standardDeviation = Math.sqrt(variance);
        double standardError = standardDeviation / Math.sqrt(simulations);

        MonteCarloResult result = new MonteCarloResult(optionPrice, standardError, simulations);
//        MonteCarloSimulator should calculate results, not decide how they are displayed.
//        Main.java should handle printing. This separation makes our code cleaner and easier to maintain.
        return result;
    }
}
