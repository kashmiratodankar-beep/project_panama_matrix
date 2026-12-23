package com.panamamatrix;

import com.panamamatrix.model.OptionContract;
import com.panamamatrix.model.OptionType;
import com.panamamatrix.model.PricingInputs;
import com.panamamatrix.pricing.GreeksCalculator;
import com.panamamatrix.pricing.ScalarPricingEngine;

import java.time.LocalDate;
import java.util.Scanner;

public class Main {


    //This is abstraction. Value is unknown but it is validated

    public static double readInput(Scanner scanner, String inputName, boolean mustBePositive) {
        while (true) {
            System.out.println("Enter " + inputName + ":");

            if (scanner.hasNextDouble()) {
                double value = scanner.nextDouble();
                if (Double.isFinite(value) && (!mustBePositive || value > 0)) {
                    return value;
                } else {
                    System.out.println(inputName + " is invalid.");
                }
            } else {
                System.out.println("Please enter a valid number.");
                scanner.next();
            }
        }
    }

    static void main(String[] args) {
        System.out.println("Application Started Successfully");
        System.out.println("Welcome to my first Quantitative Pricing Engine!");

        Scanner scanner = new Scanner(System.in);

        OptionContract callContract = new OptionContract(
                "1", "NIFTY", OptionType.Call,
                100.0, LocalDate.of(2027, 1, 13)
        );

        OptionContract putContract = new OptionContract(
                "2", "NIFTY", OptionType.Put,
                100.0, LocalDate.of(2027, 1, 13)
        );

        //        Kept outside so we can keep the inputs in try-catch block
        PricingInputs inputs;
        double marketPrice = 0.0, volatilityNum = 0.0, riskFreeRate = 0.0, timeToExpiry = 0.0;
//        validating the inputs here itself

        try {
            //Instead of four different methods, we will use one single inout method
            marketPrice = readInput(scanner, "Market Price", true);
            volatilityNum = readInput(scanner, "Volatility", true);
            riskFreeRate = readInput(scanner, "Risk Free Rate", false);
            timeToExpiry = readInput(scanner, "Time to Expiry(Years)", true);

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
            return;
        }
        inputs = new PricingInputs(marketPrice, volatilityNum, riskFreeRate, timeToExpiry);

//        Use instead of calling blackscholes directly, scalarengine will decide the optiontype
        ScalarPricingEngine pricingEngine = new ScalarPricingEngine();
        double callPrice = pricingEngine.calculatePrice(callContract, inputs);
        double putPrice = pricingEngine.calculatePrice(putContract, inputs);

        System.out.println("Call Price: " + callPrice);
        System.out.println("Put Price: " + putPrice);

        double parityDifference = callPrice - putPrice;

        double theoreticalDifference =
                inputs.getMarketPrice()
                        - (callContract.getStrikePrice()
                        * Math.exp(-inputs.getRiskFreeRate()
                        * inputs.getTimeToExpiry()));

        double error = Math.abs(parityDifference - theoreticalDifference);

        System.out.println("Parity Difference: " + parityDifference);
        System.out.println("Theoretical Difference: " + theoreticalDifference);
        System.out.println("Parity Error: " + error);

        if (error < 0.000001) {
            System.out.println("Put-Call Parity: PASSED");
        } else {
            System.out.println("Put-Call Parity: FAILED");
        }

        GreeksCalculator calculator = new GreeksCalculator();
//        CALL option
        double callDelta = calculator.calculateDelta(callContract, inputs);
        double callGamma = calculator.calculateGamma(callContract, inputs);
        double callTheta = calculator.calculateTheta(callContract, inputs);
        double callVega = calculator.calculateVega(callContract, inputs);

//        PUT option
        double putDelta = calculator.calculateDelta(putContract, inputs);
        double putGamma = calculator.calculateGamma(putContract, inputs);
        double putTheta = calculator.calculateTheta(putContract, inputs);
        double putVega = calculator.calculateVega(putContract, inputs);

        //Printing the CALL option
        System.out.println("Call Delta: " + callDelta);
        System.out.println("Call Gamma: " + callGamma);
        System.out.println("Call Theta: " + callTheta);
        System.out.println("Call Vega: " + callVega);

        //Printing the PUT option
        System.out.println("Put Delta: " + putDelta);
        System.out.println("Put Gamma: " + putGamma);
        System.out.println("Put Theta: " + putTheta);
        System.out.println("Put Vega: " + putVega);

        scanner.close();
    }
}

