package com.minishop.strategy.payment;

import java.math.BigDecimal;

/**
 * Payment strategy for Pix payments, applying a 5% discount to the subtotal.
 */
public class PixPayment implements PaymentStrategy {
    private static final BigDecimal DISCOUNT_PERCENT = new BigDecimal("0.05");

    /**
     * {@inheritDoc}
     *
     * @param subtotal the order subtotal
     * @return the subtotal minus the 5% Pix discount
     */
    @Override
    public BigDecimal calculateTotal(BigDecimal subtotal) {
        BigDecimal discount = this.calculateDiscount(subtotal);
        return subtotal.subtract(discount);
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "Pagamento via Pix"}
     */
    @Override
    public String describe() {
        return "Pagamento via Pix";
    }

    /**
     * Calculates the 5% discount amount for the given subtotal.
     *
     * @param subtotal the order subtotal
     * @return the discount amount
     */
    public BigDecimal calculateDiscount(BigDecimal subtotal) {
        return subtotal.multiply(DISCOUNT_PERCENT);
    }
}
