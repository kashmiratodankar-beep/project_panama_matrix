
package com.panamamatrix.controller;

import com.panamamatrix.model.PricingRequest;
import com.panamamatrix.model.PricingResponse;
import com.panamamatrix.service.PricingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pricing")
@CrossOrigin(origins = "http://localhost:5173")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/calculate")
    public PricingResponse calculate(@RequestBody PricingRequest request) {
        return pricingService.calculate(request);
    }

    @GetMapping("/status")
    public String getStatus() {
        return "PanamaMatrix Pricing Engine is Running!";
    }
}
