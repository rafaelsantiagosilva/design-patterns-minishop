package com.minishop.strategy.shipping;

import java.math.BigDecimal;

/**
 * Express shipping strategy that charges a fixed rate of {@code 2.00} per item.
 */
public class ExpressShipping implements ShippingStrategy {
    private static final BigDecimal RATE_BY_ITEM = new BigDecimal("2.00");

    /**
     * {@inheritDoc}
     *
     * @param totalItems the total quantity of items
     * @param subtotal   the order subtotal (unused)
     * @return {@code 2.00} multiplied by {@code totalItems}
     */
    @Override
    public BigDecimal calculate(int totalItems, BigDecimal subtotal) {
        return RATE_BY_ITEM.multiply(new BigDecimal(totalItems));
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "Expresso"}
     */
    @Override
    public String describe() {
        return "Expresso";
    }
}
