package com.minishop.strategy.payment;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PixPayment")
public class PixPaymentTest {

    @Nested
    @DisplayName("Discount Calculation")
    class DiscountCalculationTests {

        @Test
        @DisplayName("calculates a 5% discount on the subtotal")
        void shouldCalculateFivePercentDiscount() {
            PixPayment payment = new PixPayment();

            BigDecimal discount = payment.calculateDiscount(new BigDecimal("100.00"));

            assertThat(discount).isEqualByComparingTo("5.00");
        }
    }

    @Nested
    @DisplayName("Total Calculation")
    class TotalCalculationTests {

        @Test
        @DisplayName("subtracts the 5% discount from the subtotal")
        void shouldSubtractDiscountFromSubtotal() {
            PixPayment payment = new PixPayment();

            BigDecimal total = payment.calculateTotal(new BigDecimal("200.00"));

            assertThat(total).isEqualByComparingTo("190.00");
        }

        @Test
        @DisplayName("returns zero when subtotal is zero")
        void shouldReturnZeroWhenSubtotalIsZero() {
            PixPayment payment = new PixPayment();

            BigDecimal total = payment.calculateTotal(BigDecimal.ZERO);

            assertThat(total).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("Description")
    class DescriptionTests {

        @Test
        @DisplayName("returns the Pix payment description")
        void shouldReturnPixDescription() {
            PixPayment payment = new PixPayment();

            assertThat(payment.describe()).isEqualTo("Pagamento via Pix");
        }
    }
}
