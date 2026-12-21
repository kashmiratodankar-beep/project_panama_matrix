package com.panamamatrix;

import com.panamamatrix.model.OptionContract;
import com.panamamatrix.model.OptionType;
import com.panamamatrix.model.PricingInputs;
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

        scanner.close();
    }
}

