package com.minishop.strategy.shipping;

import java.math.BigDecimal;

/**
 * Store pickup shipping strategy.
 */
public class PickupShipping implements ShippingStrategy {
    /**
     * {@inheritDoc}
     *
     * @param totalItems the total quantity of items (unused)
     * @param subtotal   the order subtotal
     * @return the {@code subtotal}
     */
    @Override
    public BigDecimal calculate(int totalItems, BigDecimal subtotal) {
        return subtotal;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "Retirada"}
     */
    @Override
    public String describe() {
        return "Retirada";
    }
}
