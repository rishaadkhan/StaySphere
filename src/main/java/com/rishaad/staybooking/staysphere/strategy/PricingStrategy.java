package com.rishaad.staybooking.staysphere.strategy;

import com.rishaad.staybooking.staysphere.entity.Inventory;
import java.math.BigDecimal;

/**
 * Interface defining pricing calculation strategies.
 */
public interface PricingStrategy {
    /**
     * Calculates price based on the implemented pricing strategy.
     *
     * @param inventory inventory details used for price calculation
     * @return calculated price
     */
    BigDecimal calculatePrice(Inventory inventory);
}
