package com.panamamatrix.model;

public class MonteCarloResult {
    private final double optionPrice;
    private final double standardError;
    private final int simulations;

    public MonteCarloResult(double optionPrice, double standardError, int simulations) {
        this.optionPrice = optionPrice;
        this.standardError = standardError;
        this.simulations = simulations;
    }

    public double getOptionPrice() {
        return optionPrice;
    }

    public double getStandardError() {
        return standardError;
    }

    public int getSimulations() {
        return simulations;
    }
}
