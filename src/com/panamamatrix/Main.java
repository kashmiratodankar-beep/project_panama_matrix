package com.panamamatrix;

import com.panamamatrix.model.OptionContract;
import com.panamamatrix.model.OptionType;
import com.panamamatrix.model.PricingInputs;
import com.panamamatrix.pricing.BlackScholes;
import com.panamamatrix.pricing.NormalDistribution;

import java.time.LocalDate;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    static void main(String[] args) {
        System.out.println("Application Started Successfully");
        System.out.println("Welcome to my first Quantitative Pricing Engine!");

        Scanner scanner = new Scanner(System.in);

        OptionContract contract = new OptionContract("1", "NIFTY", OptionType.Put, 100.0, LocalDate.of(2027, 1, 13));
//        Object class toString() method override
        System.out.println("Successful: \n" + contract);
//        One by one calling the public getters
        System.out.println("Contract ID: " + contract.getContractId());
        System.out.println("Symbol: " + contract.getUnderlyingSymbol());
        System.out.println("Strike Price: " + contract.getStrikePrice());
        System.out.println("Option type: " + contract.getOptionType());
        System.out.println("Expiry Date: " + contract.getExpiryDate());
        //        Kept outside so we can keep the inputs in try-catch block
        PricingInputs inputs;
//        validating the inputs here itself
        try {
            System.out.println("Enter Market Price:");
            double marketPrice = scanner.nextDouble();
            System.out.println("Market Price: " + marketPrice);

            System.out.println("Enter Volatility:");
            double volatilityNum = scanner.nextDouble();
            System.out.println("Volatility: " + volatilityNum);

            System.out.println("Enter Risk Free Rate:");
            double riskFreeRate = scanner.nextDouble();
            System.out.println("Risk Free Rate: " + riskFreeRate);

            System.out.println("Enter Expiry Time (Years):");
            double timeToExpiry = scanner.nextDouble();
            System.out.println("Time to Expiry: " + timeToExpiry);

            inputs = new PricingInputs(marketPrice, volatilityNum, riskFreeRate, timeToExpiry);

            System.out.println("\nMarket Price: " + inputs.getMarketPrice());
            System.out.println("Volatility: " + inputs.getVolatility());
            System.out.println("Risk free Rate: " + inputs.getRiskFreeRate());
            System.out.println("Time to Expiry (Years): " + inputs.getTimeToExpiry());
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
            return;
        } catch (InputMismatchException e) {
            System.out.println("Please enter a valid number.");
            return;
        }
        BlackScholes priceEngine = new BlackScholes();
        double d1 = priceEngine.calculateD1(contract, inputs);
        System.out.println("\nDouble D1: " + d1);
        double d2 = priceEngine.calculateD2(contract, inputs);
        System.out.println("Double D2: " + d2);
        System.out.println("N(d1): " + priceEngine.calculateNd1(contract, inputs));
        System.out.println("N(d2): " + priceEngine.calculateNd2(contract, inputs));
        double callPrice = priceEngine.calculateCallPrice(contract, inputs);
        System.out.println("Call Price: " + callPrice);
        double putPrice = priceEngine.calculatePutPrice(contract, inputs);
        System.out.println("Put Price: " + putPrice);

        NormalDistribution normal = new NormalDistribution();
        System.out.println("N(0): " + normal.cumulativeProbability(0));
        System.out.println("N(0.5): " + normal.cumulativeProbability(0.5));
        System.out.println("N(-0.5): " + normal.cumulativeProbability(-0.5));

        scanner.close();
    }
}

