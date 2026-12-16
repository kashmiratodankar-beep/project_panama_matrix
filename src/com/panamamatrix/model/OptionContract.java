package com.panamamatrix.model;

import java.time.LocalDate;

public class OptionContract {
    //    We don't want other classes changing the contract's fields directly.
    private String contractId;
    private String underlyingSymbol;
    private OptionType optionType;
    private double strikePrice;
    private LocalDate expiryDate;

    // We want to print the fields as Java Object class is printed
    @Override
    public String toString() {

        // Return all five contract fields as a readable String
        return "Contract ID: " + contractId + ", Symbol: "+underlyingSymbol
                + ", Option Type: "+optionType + ", Strike Price: "+strikePrice
                +", Expiry Date: "+expiryDate+"\n";
    }

    public OptionContract(
            String contractId,
            String underlyingSymbol,
            OptionType optionType,
            double strikePrice,
            LocalDate expiryDate) {

        this.contractId = contractId;
        this.underlyingSymbol = underlyingSymbol;
        this.optionType = optionType;
        this.strikePrice = strikePrice;
        this.expiryDate = expiryDate;
    }

    public String getContractId(){
        return contractId;
    }
    public String getUnderlyingSymbol(){
        return underlyingSymbol;
    }
    public double getStrikePrice(){
        return strikePrice;
    }

    public OptionType getOptionType() {
        return optionType;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }
}

