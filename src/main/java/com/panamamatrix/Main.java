package com.panamamatrix;

import com.panamamatrix.model.OptionContract;
import com.panamamatrix.model.OptionType;
import com.panamamatrix.model.PricingInputs;
import com.panamamatrix.pricing.GreeksCalculator;
import com.panamamatrix.pricing.MonteCarloSimulator;
import com.panamamatrix.pricing.ScalarPricingEngine;
import com.panamamatrix.model.MonteCarloResult;
import com.panamamatrix.util.TimeToExpiryCalculator;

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

    public static void main(String[] args) {
        System.out.println("Application Started Successfully");
        System.out.println("Welcome to my first Quantitative Pricing Engine!");

        Scanner scanner = new Scanner(System.in);

        LocalDate expiryDate;

        while (true) {
            System.out.println("Enter Expiry Date (YYYY-MM-DD):");

            try {
                expiryDate = LocalDate.parse(scanner.nextLine());

                if (!expiryDate.isAfter(LocalDate.now())) {
                    System.out.println("Expiry date must be in the future.");
                    continue;
                }

                break;

            } catch (java.time.format.DateTimeParseException exception) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            }
        }

        OptionContract callContract = new OptionContract(
                "1", "NIFTY", OptionType.Call,
                100.0, expiryDate
        );

        OptionContract putContract = new OptionContract(
                "2", "NIFTY", OptionType.Put,
                100.0, expiryDate
        );

        //        Kept outside so we can keep the inputs in try-catch block
        PricingInputs inputs;
        double underlyingPrice = 0.0, volatilityNum = 0.0, riskFreeRate = 0.0;

        TimeToExpiryCalculator expiry = new TimeToExpiryCalculator();

        double timeToExpiry = expiry.calculateTimeToExpiry(
                callContract.getExpiryDate()
        );

        underlyingPrice = readInput(scanner, "Underlying Price", true);
        volatilityNum = readInput(scanner, "Volatility", true);
        riskFreeRate = readInput(scanner, "Risk Free Rate", false);
        System.out.println("Time to Expiry: " + timeToExpiry);
//        timeToExpiry = readInput(scanner, "Time to Expiry(Years)", true);

        inputs = new PricingInputs(underlyingPrice, volatilityNum, riskFreeRate, timeToExpiry);

//        Use instead of calling blackscholes directly, scalarengine will decide the optiontype
        ScalarPricingEngine pricingEngine = new ScalarPricingEngine();
        double callPrice = pricingEngine.calculatePrice(callContract, inputs);
        double putPrice = pricingEngine.calculatePrice(putContract, inputs);

        System.out.println("Call Price: " + callPrice);
        System.out.println("Put Price: " + putPrice);

        double parityDifference = callPrice - putPrice;

        double theoreticalDifference =
                inputs.getUnderlyingPrice()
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

//        MonteCarloSimulator
        MonteCarloSimulator monteCarlo = new MonteCarloSimulator();
        MonteCarloResult monteCarloCall = monteCarlo.simulateOptionPrice(
                underlyingPrice, callContract.getStrikePrice(), riskFreeRate, volatilityNum, timeToExpiry,
                OptionType.Call, 100000
        );
        MonteCarloResult monteCarloPut = monteCarlo.simulateOptionPrice(
                underlyingPrice, putContract.getStrikePrice(), riskFreeRate, volatilityNum, timeToExpiry,
                OptionType.Put, 100000
        );

        System.out.println("Monte Carlo Call Price: " + monteCarloCall.getOptionPrice());
        System.out.println("Monte Carlo Call Standard Error: " + monteCarloCall.getStandardError());

        System.out.println("Monte Carlo Put Price: " + monteCarloPut.getOptionPrice());
        System.out.println("Monte Carlo Put Standard Error: " + monteCarloPut.getStandardError());

        int[] simulationCounts = {1000, 10000, 100000, 1000000};

        for (int simulations : simulationCounts) {
            MonteCarloSimulator simulator = new MonteCarloSimulator();
            MonteCarloResult callResult = simulator.simulateOptionPrice(
                    underlyingPrice, callContract.getStrikePrice(), riskFreeRate, volatilityNum, timeToExpiry,
                    OptionType.Call, simulations
            );
            MonteCarloResult putResult = simulator.simulateOptionPrice(
                    underlyingPrice, putContract.getStrikePrice(), riskFreeRate, volatilityNum, timeToExpiry,
                    OptionType.Put, simulations
            );

            double differenceCall = Math.abs(callResult.getOptionPrice() - callPrice);
            double differencePut = Math.abs(putResult.getOptionPrice() - putPrice);

            System.out.println("\nSimulations: " + simulations);
            System.out.println("Call Monte Carlo Price: " + callResult.getOptionPrice());
            System.out.println("Put Monte Carlo Price: " + putResult.getOptionPrice());
            System.out.println("Call Standard Error: " + callResult.getStandardError());
            System.out.println("Put Standard Error: " + putResult.getStandardError());
            System.out.println("Call Difference from Black-Scholes: " + differenceCall);
            System.out.println("Put Difference from Black-Scholes: " + differencePut);
        }

        scanner.close();
    }
}

