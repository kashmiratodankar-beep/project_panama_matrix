
package com.panamamatrix.service;

import com.panamamatrix.model.OptionContract;
import com.panamamatrix.model.OptionType;
import com.panamamatrix.model.PricingInputs;
import com.panamamatrix.model.PricingRequest;
import com.panamamatrix.model.PricingResponse;
import com.panamamatrix.pricing.GreeksCalculator;
import com.panamamatrix.pricing.ScalarPricingEngine;
import com.panamamatrix.util.TimeToExpiryCalculator;
import org.springframework.stereotype.Service;

@Service
public class PricingService {

    private final ScalarPricingEngine pricingEngine =
            new ScalarPricingEngine();

    private final GreeksCalculator greeksCalculator =
            new GreeksCalculator();

    private final TimeToExpiryCalculator timeCalculator =
            new TimeToExpiryCalculator();

    public PricingResponse calculate(PricingRequest request) {

        double timeToExpiry =
                timeCalculator.calculateTimeToExpiry(request.expiryDate());

        PricingInputs inputs = new PricingInputs(
                request.underlyingPrice(),
                request.volatility(),
                request.riskFreeRate(),
                timeToExpiry
        );

        OptionContract call = new OptionContract(
                "CALL-001", "NIFTY", OptionType.Call,
                request.strikePrice(), request.expiryDate()
        );

        OptionContract put = new OptionContract(
                "PUT-001", "NIFTY", OptionType.Put,
                request.strikePrice(), request.expiryDate()
        );

        double callPrice = pricingEngine.calculatePrice(call, inputs);
        double putPrice = pricingEngine.calculatePrice(put, inputs);

        double callDelta = greeksCalculator.calculateDelta(call, inputs);
        double putDelta = greeksCalculator.calculateDelta(put, inputs);
        double gamma = greeksCalculator.calculateGamma(call, inputs);
        double callTheta = greeksCalculator.calculateTheta(call, inputs);
        double putTheta = greeksCalculator.calculateTheta(put, inputs);
        double vega = greeksCalculator.calculateVega(call, inputs);

        return new PricingResponse(
                callPrice,
                putPrice,
                timeToExpiry,
                callDelta,
                putDelta,
                gamma,
                callTheta,
                putTheta,
                vega
        );
    }
}
