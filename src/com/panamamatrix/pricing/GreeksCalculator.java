package com.panamamatrix.pricing;

import com.panamamatrix.model.OptionContract;
import com.panamamatrix.model.OptionType;
import com.panamamatrix.model.PricingInputs;

public class GreeksCalculator {
    private final BlackScholes scholes = new BlackScholes();
    private final NormalDistribution normal = new NormalDistribution();

    //    Implement Delta
    public double calculateDelta(OptionContract contract, PricingInputs inputs) {
        OptionType option = contract.getOptionType();
        double deltaCalc = 0.0;
        if (option == OptionType.Call) {
            deltaCalc = scholes.calculateNd1(contract, inputs);
        } else if (option == OptionType.Put) {
            deltaCalc = (scholes.calculateNd1(contract, inputs)) - 1;
        } else {
            throw new IllegalArgumentException("Unsupported option type");
        }
        return deltaCalc;
    }

    //    Implement Gamma
    public double calculateGamma(OptionContract contract, PricingInputs inputs) {
        double numerator = normal.probabilityDensity(scholes.calculateD1(contract, inputs));
        double denominator = (inputs.getUnderlyingPrice() * inputs.getVolatility()) * Math.sqrt(inputs.getTimeToExpiry());
        return numerator / denominator;
    }

    //    Implement Theta
    public double calculateTheta(OptionContract contract, PricingInputs inputs) {
        OptionType option = contract.getOptionType();
        double thetaCalc = 0.0;
        if (option == OptionType.Call) {
            double firstCalc = (inputs.getUnderlyingPrice() * normal.probabilityDensity(scholes.calculateD1(contract, inputs)) * inputs.getVolatility()) / (2 * (Math.sqrt(inputs.getTimeToExpiry())));
            double secondCalc = inputs.getRiskFreeRate() * contract.getStrikePrice() * Math.exp(-inputs.getRiskFreeRate() * inputs.getTimeToExpiry()) * scholes.calculateNd2(contract, inputs);
            thetaCalc = -firstCalc - secondCalc;
        } else if (option == OptionType.Put) {
            double firstCalc = (inputs.getUnderlyingPrice() * normal.probabilityDensity(scholes.calculateD1(contract, inputs)) * inputs.getVolatility()) / (2 * (Math.sqrt(inputs.getTimeToExpiry())));
            double secondCalc = inputs.getRiskFreeRate() * contract.getStrikePrice() * Math.exp(-inputs.getRiskFreeRate() * inputs.getTimeToExpiry()) * (normal.cumulativeProbability(-scholes.calculateD2(contract, inputs)));
            thetaCalc = -firstCalc + secondCalc;
        } else {
            throw new IllegalArgumentException("Unsupported option type");
        }
        return thetaCalc / 365.0;
        //This formula calculates annual Theta. Since we're using daily Theta in this project
    }

    //    Implement Vega
    public double calculateVega(OptionContract contract, PricingInputs inputs) {
        double firstTerm = inputs.getUnderlyingPrice() * Math.sqrt(inputs.getTimeToExpiry());
        double secondTerm = normal.probabilityDensity(scholes.calculateD1(contract, inputs));
        return (firstTerm * secondTerm) / 100.0;
        //dividing by 100 to express Vega per 1 percentage-point change in volatility
    }
}
