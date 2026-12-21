package com.panamamatrix.pricing;

import com.panamamatrix.model.OptionContract;
import com.panamamatrix.model.OptionType;
import com.panamamatrix.model.PricingInputs;

public class ScalarPricingEngine {
    private final BlackScholes blackScholes = new BlackScholes();

    public double calculatePrice(OptionContract contract, PricingInputs inputs) {
        OptionType optionType = contract.getOptionType();
        if (optionType == OptionType.Call) {
            return blackScholes.calculateCallPrice(contract, inputs);
        } else if (optionType == OptionType.Put) {
            return blackScholes.calculatePutPrice(contract, inputs);
        } else {
            throw new IllegalArgumentException("Unsupported option type");
        }
    }
}
