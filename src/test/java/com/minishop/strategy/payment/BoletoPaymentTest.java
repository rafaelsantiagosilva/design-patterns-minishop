package com.minishop.strategy.payment;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BoletoPayment")
public class BoletoPaymentTest {

    @Nested
    @DisplayName("Total Calculation")
    class TotalCalculationTests {

        @Test
        @DisplayName("adds the fixed fee of 0.05 to the subtotal")
        void shouldAddFixedFeeToSubtotal() {
            BoletoPayment payment = new BoletoPayment();

            BigDecimal total = payment.calculateTotal(new BigDecimal("100.00"));

            assertThat(total).isEqualByComparingTo("103.50");
        }

        @Test
        @DisplayName("returns the fixed fee when subtotal is zero")
        void shouldReturnFixedFeeWhenSubtotalIsZero() {
            BoletoPayment payment = new BoletoPayment();

            BigDecimal total = payment.calculateTotal(BigDecimal.ZERO);

            assertThat(total).isEqualByComparingTo("3.50");
        }
    }

    @Nested
    @DisplayName("Description")
    class DescriptionTests {

        @Test
        @DisplayName("returns the Boleto payment description")
        void shouldReturnBoletoDescription() {
            BoletoPayment payment = new BoletoPayment();

            assertThat(payment.describe()).isEqualTo("Pagamento via Boleto");
        }
    }
}
