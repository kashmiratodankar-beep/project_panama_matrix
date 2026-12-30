package com.panamamatrix.pricing;

import com.panamamatrix.model.OptionContract;
import com.panamamatrix.model.PricingInputs;

public class BlackScholes {
    //    CALL Pricing
    //adding the connection so we can reuse the instance field
    private final NormalDistribution normal = new NormalDistribution();

    public double calculateD1(
            OptionContract contract,
            PricingInputs inputs) {
        double underlyingPrice = inputs.getUnderlyingPrice();
        double strikePrice = contract.getStrikePrice();
        double riskFreeRate = inputs.getRiskFreeRate();
        double volatility = inputs.getVolatility();
        double timeToExpiry = inputs.getTimeToExpiry();

        double logMarketToStrikeRatio = Math.log(underlyingPrice / strikePrice);
        double volatilityTerm = (riskFreeRate + (volatility * volatility) / 2.0) * timeToExpiry;
        double numerator = logMarketToStrikeRatio + volatilityTerm;

        double denominator = volatility * Math.sqrt(timeToExpiry);

        return numerator / denominator;
    }

    public double calculateD2(OptionContract contract, PricingInputs inputs) {
        double d1 = calculateD1(contract, inputs);
        double volatility = inputs.getVolatility();
        double timeToExpiry = inputs.getTimeToExpiry();

        return d1 - (volatility * Math.sqrt(timeToExpiry));

    }

    public double calculateNd1(OptionContract contract, PricingInputs inputs) {
        double d1 = calculateD1(contract, inputs);
        double Nd1 = normal.cumulativeProbability(d1);
        return Nd1;
    }

    public double calculateNd2(OptionContract contract, PricingInputs inputs) {
        double d2 = calculateD2(contract, inputs);
        double Nd2 = normal.cumulativeProbability(d2);
        return Nd2;
    }

    public double calculateCallPrice(
            OptionContract contract,
            PricingInputs inputs) {
        double underlyingPrice = inputs.getUnderlyingPrice();
        double strikePrice = contract.getStrikePrice();
        double riskFreeRate = inputs.getRiskFreeRate();
        double timeToExpiry = inputs.getTimeToExpiry();

//            C=SN(d_1 )-Ke^(-rT) N(d_2 )
        double Nd1 = calculateNd1(contract, inputs);
        double Nd2 = calculateNd2(contract, inputs);

        double firstTerm = underlyingPrice * Nd1;
        double secondExponential = Math.exp(-riskFreeRate * timeToExpiry);
        double secondTerm = strikePrice * secondExponential * Nd2;

        return firstTerm - secondTerm;
    }

    //    PUT Pricing
    public double calculatePutPrice(OptionContract contract, PricingInputs inputs) {
//        P = K e^{-rT}N(-d2)-S N(-d1)
        double underlyingPrice = inputs.getUnderlyingPrice();
        double strikePrice = contract.getStrikePrice();
        double riskFreeRate = inputs.getRiskFreeRate();
        double timeToExpiry = inputs.getTimeToExpiry();

        double negativeNd1 = normal.cumulativeProbability(-calculateD1(contract, inputs));
        double negativeNd2 = normal.cumulativeProbability(-calculateD2(contract, inputs));

        double firstTerm = (strikePrice * Math.exp(-riskFreeRate * timeToExpiry)) * negativeNd2;
        double secondTerm = underlyingPrice * negativeNd1;

        return firstTerm - secondTerm;
    }
}
