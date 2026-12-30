
package com.panamamatrix.model;

public record PricingResponse(
        double callPrice,
        double putPrice,
        double timeToExpiry
) {
}
