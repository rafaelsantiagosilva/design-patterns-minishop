package com.minishop.strategy.payment;

import java.math.BigDecimal;

/**
 * Strategy interface for calculating the final payment total and describing a payment method.
 */
public interface PaymentStrategy {
    /**
     * Calculates the final total amount based on the given subtotal.
     *
     * @param subtotal the order subtotal before payment adjustments
     * @return the final total amount
     */
    public BigDecimal calculateTotal(BigDecimal subtotal);

    /**
     * Returns a human-readable description of the payment method.
     *
     * @return the payment method description
     */
    public String describe();
}
