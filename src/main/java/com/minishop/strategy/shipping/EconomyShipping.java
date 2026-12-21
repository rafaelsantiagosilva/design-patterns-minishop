package com.minishop.strategy.shipping;

import java.math.BigDecimal;

/**
 * Economy shipping strategy that charges a fixed rate of {@code 15.00},
 * or {@link BigDecimal#ZERO} when the subtotal exceeds the configured free-shipping threshold.
 */
public class EconomyShipping implements ShippingStrategy {
    private static final BigDecimal FIXED_RATE = new BigDecimal("15.00");

    private BigDecimal freeThreshold = BigDecimal.ZERO;

    /**
     * Creates an economy shipping strategy with the given free-shipping threshold.
     *
     * @param freeThreshold the subtotal threshold above which shipping is free
     */
    public EconomyShipping(BigDecimal freeThreshold) {
        this.freeThreshold = freeThreshold;
    }

    /**
     * {@inheritDoc}
     *
     * @param totalItems the total quantity of items (unused)
     * @param subtotal   the order subtotal
     * @return {@link BigDecimal#ZERO} if {@code subtotal} is greater than {@code freeThreshold},
     *         otherwise {@code 15.00}
     */
    @Override
    public BigDecimal calculate(int totalItems, BigDecimal subtotal) {
        if (subtotal.compareTo(this.freeThreshold) > 0) return BigDecimal.ZERO;
        return FIXED_RATE;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "Econômico"}
     */
    @Override
    public String describe() {
        return "Econômico";
    }
}
