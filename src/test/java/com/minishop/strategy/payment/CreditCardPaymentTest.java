package com.minishop.strategy.payment;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CreditCardPayment")
public class CreditCardPaymentTest {

    @Nested
    @DisplayName("Interest Calculation")
    class InterestCalculationTests {

        @Test
        @DisplayName("applies no interest for up to 3 installments")
        void shouldApplyNoInterestForUpToThreeInstallments() {
            CreditCardPayment payment = new CreditCardPayment(3);

            BigDecimal interest = payment.calculateInterest(new BigDecimal("100.00"));

            assertThat(interest).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("applies 2% interest per installment when installments exceed 3")
        void shouldApplyInterestWhenInstallmentsExceedThree() {
            CreditCardPayment payment = new CreditCardPayment(5);

            BigDecimal interest = payment.calculateInterest(new BigDecimal("100.00"));

            assertThat(interest).isEqualByComparingTo("10.00");
        }
    }

    @Nested
    @DisplayName("Total Calculation")
    class TotalCalculationTests {

        @Test
        @DisplayName("returns the subtotal unchanged for up to 3 installments")
        void shouldReturnSubtotalUnchangedForUpToThreeInstallments() {
            CreditCardPayment payment = new CreditCardPayment(2);

            BigDecimal total = payment.calculateTotal(new BigDecimal("200.00"));

            assertThat(total).isEqualByComparingTo("200.00");
        }

        @Test
        @DisplayName("adds calculated interest to the subtotal when installments exceed 3")
        void shouldAddInterestToSubtotalWhenInstallmentsExceedThree() {
            CreditCardPayment payment = new CreditCardPayment(4);

            BigDecimal total = payment.calculateTotal(new BigDecimal("100.00"));

            assertThat(total).isEqualByComparingTo("108.00");
        }
    }

    @Nested
    @DisplayName("Description and Installments")
    class DescriptionAndInstallmentsTests {

        @Test
        @DisplayName("returns the configured number of installments")
        void shouldReturnInstallments() {
            CreditCardPayment payment = new CreditCardPayment(6);

            assertThat(payment.getInstallments()).isEqualTo(6);
        }

        @Test
        @DisplayName("includes the installment count in the payment description")
        void shouldIncludeInstallmentsInDescription() {
            CreditCardPayment payment = new CreditCardPayment(6);

            assertThat(payment.describe()).isEqualTo("Pagamento em Cartão de Crédito (x6)");
        }
    }
}
