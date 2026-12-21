package com.minishop.strategy.payment;

import java.math.BigDecimal;

/**
 * Payment strategy for Boleto payments, which adds a fixed fee of {@code 0.05} to the subtotal.
 */
public class BoletoPayment implements PaymentStrategy {
    private static final BigDecimal FIXED_RATE = new BigDecimal("3.50");

    /**
     * {@inheritDoc}
     *
     * @param subtotal the order subtotal
     * @return the subtotal plus the fixed Boleto fee
     */
    @Override
    public BigDecimal calculateTotal(BigDecimal subtotal) {
        return subtotal.add(FIXED_RATE);
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "Pagamento via Boleto"}
     */
    @Override
    public String describe() {
        return "Pagamento via Boleto";
    }
}
