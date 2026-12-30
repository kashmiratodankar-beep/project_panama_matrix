
package com.panamamatrix.controller;

import com.panamamatrix.model.*;
import com.panamamatrix.pricing.ScalarPricingEngine;
import com.panamamatrix.util.TimeToExpiryCalculator;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/pricing")
@CrossOrigin(origins = "http://localhost:5173")
public class PricingController {

    private final ScalarPricingEngine pricingEngine =
            new ScalarPricingEngine();

    private final TimeToExpiryCalculator timeCalculator =
            new TimeToExpiryCalculator();

    @GetMapping("/status")
    public String checkStatus() {
        return "PanamaMatrix Pricing Engine is Running!";
    }

    @PostMapping("/calculate")
    public PricingResponse calculatePrice(
            @RequestBody PricingRequest request) {

        LocalDate expiryDate = request.expiryDate();

        double timeToExpiry =
                timeCalculator.calculateTimeToExpiry(expiryDate);

        PricingInputs inputs = new PricingInputs(
                request.underlyingPrice(),
                request.volatility(),
                request.riskFreeRate(),
                timeToExpiry
        );

        OptionContract callContract = new OptionContract(
                "CALL-001",
                "NIFTY",
                OptionType.Call,
                request.strikePrice(),
                expiryDate
        );

        OptionContract putContract = new OptionContract(
                "PUT-001",
                "NIFTY",
                OptionType.Put,
                request.strikePrice(),
                expiryDate
        );

        double callPrice =
                pricingEngine.calculatePrice(callContract, inputs);

        double putPrice =
                pricingEngine.calculatePrice(putContract, inputs);

        return new PricingResponse(
                callPrice,
                putPrice,
                timeToExpiry
        );
    }
}
