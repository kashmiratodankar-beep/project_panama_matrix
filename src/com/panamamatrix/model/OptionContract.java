package com.panamamatrix.model;

import java.time.LocalDate;

public class OptionContract {
    //    We don't want other classes changing the contract's fields directly.
    private final String contractId;
    private final String underlyingSymbol;
    private final OptionType optionType;
    private final double strikePrice;
    private final LocalDate expiryDate;

    // We want to print the fields as Java Object class is printed
    @Override
    public String toString() {

        // Return all five contract fields as a readable String
        return "Contract ID: " + contractId + ", Symbol: " + underlyingSymbol
                + ", Option Type: " + optionType + ", Strike Price: " + strikePrice
                + ", Expiry Date: " + expiryDate;
    }

    public OptionContract(
            String contractId,
            String underlyingSymbol,
            OptionType optionType,
            double strikePrice,
            LocalDate expiryDate) {

        if (contractId == null || contractId.isBlank()) {
            throw new IllegalArgumentException("Contract ID cannot be empty");
        }

        if (underlyingSymbol == null || underlyingSymbol.isBlank()) {
            throw new IllegalArgumentException("Underlying symbol cannot be empty");
        }

        if (optionType == null) {
            throw new IllegalArgumentException("Option type cannot be null");
        }

        if (!Double.isFinite(strikePrice) || strikePrice <= 0) {
            throw new IllegalArgumentException(
                    "Strike price must be finite and greater than zero"
            );
        }

        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date cannot be null");
        }

        this.contractId = contractId;
        this.underlyingSymbol = underlyingSymbol;
        this.optionType = optionType;
        this.strikePrice = strikePrice;
        this.expiryDate = expiryDate;
    }

    public String getContractId() {
        return contractId;
    }

    public String getUnderlyingSymbol() {
        return underlyingSymbol;
    }

    public double getStrikePrice() {
        return strikePrice;
    }

    public OptionType getOptionType() {
        return optionType;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }
}

