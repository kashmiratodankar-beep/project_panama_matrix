package com.panamamatrix.pricing;

import com.panamamatrix.model.OptionContract;
import com.panamamatrix.model.PricingInputs;

public class BlackScholes {
//    CALL Pricing

    public double calculateD1(
            OptionContract contract,
            PricingInputs inputs) {
        double S = inputs.getMarketPrice();
        double K = contract.getStrikePrice();
        double r = inputs.getRiskFreeRate();
        double sigma = inputs.getVolatility();
        double T = inputs.getTimeToExpiry();

        double logSK = Math.log(S / K);
        double vol = (r + (sigma * sigma) / 2.0) * T;
        double numerator = logSK + vol;

        double denominator = sigma * Math.sqrt(T);

        double d1 = numerator / denominator;

        return d1;
    }

    public double calculateD2(OptionContract contract, PricingInputs inputs) {
        double d1 = calculateD1(contract, inputs);
        double sigma = inputs.getVolatility();
        double T = inputs.getTimeToExpiry();

        double d2 = d1 - (sigma * Math.sqrt(T));

        return d2;
    }

    public double calculateNd1(OptionContract contract, PricingInputs inputs) {
        double d1 = calculateD1(contract, inputs);
        NormalDistribution normal = new NormalDistribution();
        double Nd1 = normal.cumulativeProbability(d1);
        return Nd1;
    }

    public double calculateNd2(OptionContract contract, PricingInputs inputs) {
        double d2 = calculateD2(contract, inputs);
        NormalDistribution normal = new NormalDistribution();
        double Nd2 = normal.cumulativeProbability(d2);
        return Nd2;
    }

    public double calculateCallPrice(
            OptionContract contract,
            PricingInputs inputs) {
        double S = inputs.getMarketPrice();
        double K = contract.getStrikePrice();
        double r = inputs.getRiskFreeRate();
        double T = inputs.getTimeToExpiry();

//            C=SN(d_1 )-Ke^(-rT) N(d_2 )
        double Nd1 = calculateNd1(contract, inputs);
        double Nd2 = calculateNd2(contract, inputs);

        double firstTerm = S * Nd1;
        double secondExponential = Math.exp(-r * T);
        double secondTerm = K * secondExponential * Nd2;

        double calculation = firstTerm - secondTerm;

        return calculation;
    }

    //    PUT Pricing
    public double calculatePutPrice(OptionContract contract, PricingInputs inputs) {
//        P = K e^{-rT}N(-d2)-S N(-d1)
        double S = inputs.getMarketPrice();
        double K = contract.getStrikePrice();
        double r = inputs.getRiskFreeRate();
        double T = inputs.getTimeToExpiry();

        NormalDistribution normal = new NormalDistribution();
        double negativeNd1 = normal.cumulativeProbability(-calculateD1(contract, inputs));
        double negativeNd2 = normal.cumulativeProbability(-calculateD2(contract, inputs));

        double firstTerm = (K * Math.exp(-r * T)) * negativeNd2;
        double secondTerm = S * negativeNd1;

        double calculation = firstTerm - secondTerm;

        return calculation;
    }
}
