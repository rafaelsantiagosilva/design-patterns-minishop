package com.minishop.strategy.shipping;

import java.math.BigDecimal;

/**
 * Strategy interface for calculating shipping costs and describing a shipping method.
 */
public interface ShippingStrategy {
    /**
     * Calculates the shipping cost based on the total number of items and the order subtotal.
     *
     * @param totalItems the total quantity of items in the order
     * @param subtotal   the order subtotal before shipping
     * @return the calculated shipping cost
     */
    public BigDecimal calculate(int totalItems, BigDecimal subtotal);

    /**
     * Returns a human-readable description of the shipping method.
     *
     * @return the shipping method description
     */
    public String describe();
}
