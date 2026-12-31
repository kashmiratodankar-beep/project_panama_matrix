
package com.panamamatrix.model;

public record PricingResponse(
        double callPrice,
        double putPrice,
        double timeToExpiry,
        double callDelta,
        double putDelta,
        double gamma,
        double callTheta,
        double putTheta,
        double vega
) {
}
