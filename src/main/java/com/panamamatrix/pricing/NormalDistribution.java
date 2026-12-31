package com.panamamatrix.pricing;

//Reviewed
// * Calculates the cumulative probability of the standard normal distribution.

//CDF
public class NormalDistribution {
    public double cumulativeProbability(double x) {
        double absX = Math.abs(x);
        double t = 1.0 / (1.0 + 0.2316419 * absX);

        double t2 = t * t;
        double t3 = t2 * t;
        double t4 = t3 * t;
        double t5 = t4 * t;

        double polynomial =
                0.319381530 * t
                        - 0.356563782 * t2
                        + 1.781477937 * t3
                        - 1.821255978 * t4
                        + 1.330274429 * t5;

        double exponent = -(absX * absX) / 2.0;
        double expValue = Math.exp(exponent);

        double denominator = Math.sqrt(Math.PI * 2.0);
        double density = expValue / denominator;

        double result = density * polynomial;

        if (x >= 0) {
            return 1.0 - result;
        } else {
            return result;
        }
    }

    //    PDF
    public double probabilityDensity(double x) {
        double denominator = 1.0 / (Math.sqrt(2.0 * Math.PI));
        double exponent = -Math.pow(x, 2) / 2.0;
        double eValue = Math.exp(exponent);
        return denominator * eValue;
    }
}
