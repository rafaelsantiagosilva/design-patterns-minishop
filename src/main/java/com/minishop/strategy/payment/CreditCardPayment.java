package com.minishop.strategy.payment;

import java.math.BigDecimal;

/**
 * Payment strategy for credit card payments, supporting installment-based interest calculation.
 * Payments with up to 3 installments have no interest; above 3 installments, a 2% rate per
 * installment is applied to the subtotal.
 */
public class CreditCardPayment implements PaymentStrategy {
    private static final BigDecimal INTEREST_BY_INSTALLMENT = new BigDecimal("0.02");
    private final int installments;

    /**
     * Creates a credit card payment strategy with the specified number of installments.
     *
     * @param installments the number of installments
     */
    public CreditCardPayment(int installments) {
        this.installments = installments;
    }

    /**
     * {@inheritDoc}
     *
     * @param subtotal the order subtotal
     * @return the subtotal plus any applicable installment interest
     */
    @Override
    public BigDecimal calculateTotal(BigDecimal subtotal) {
        BigDecimal interests = this.calculateInterest(subtotal);
        return subtotal.add(interests);
    }

    /**
     * {@inheritDoc}
     *
     * @return a description including the number of installments
     */
    @Override
    public String describe() {
        return "Pagamento em Cartão de Crédito (x" + this.installments + ")";
    }

    /**
     * Calculates the interest amount for the given subtotal based on the number of installments.
     * Returns {@link BigDecimal#ZERO} when installments are 3 or fewer.
     *
     * @param subtotal the order subtotal
     * @return the calculated interest amount
     */
    public BigDecimal calculateInterest(BigDecimal subtotal) {
        if (this.installments <= 3) return BigDecimal.ZERO;
        BigDecimal interests = INTEREST_BY_INSTALLMENT.multiply(new BigDecimal(this.installments));
        return subtotal.multiply(interests);
    }

    /**
     * Returns the configured number of installments.
     *
     * @return the number of installments
     */
    public int getInstallments() {
        return this.installments;
    }
}
