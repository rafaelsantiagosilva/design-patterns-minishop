package com.minishop.strategy.shipping;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("EconomyShipping")
public class EconomyShippingTest {

    @Nested
    @DisplayName("Shipping Calculation")
    class ShippingCalculationTests {

        @Test
        @DisplayName("charges fixed rate of 15.00 when subtotal is below threshold")
        void shouldChargeFixedRateWhenSubtotalIsBelowThreshold() {
            EconomyShipping shipping = new EconomyShipping(new BigDecimal("100.00"));

            BigDecimal cost = shipping.calculate(3, new BigDecimal("80.00"));

            assertThat(cost).isEqualByComparingTo("15.00");
        }

        @Test
        @DisplayName("charges fixed rate of 15.00 when subtotal equals threshold")
        void shouldChargeFixedRateWhenSubtotalEqualsThreshold() {
            EconomyShipping shipping = new EconomyShipping(new BigDecimal("100.00"));

            BigDecimal cost = shipping.calculate(3, new BigDecimal("100.00"));

            assertThat(cost).isEqualByComparingTo("15.00");
        }

        @Test
        @DisplayName("returns zero when subtotal exceeds threshold")
        void shouldReturnZeroWhenSubtotalExceedsThreshold() {
            EconomyShipping shipping = new EconomyShipping(new BigDecimal("100.00"));

            BigDecimal cost = shipping.calculate(3, new BigDecimal("100.01"));

            assertThat(cost).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("Description")
    class DescriptionTests {

        @Test
        @DisplayName("returns the Economy shipping description")
        void shouldReturnEconomyDescription() {
            EconomyShipping shipping = new EconomyShipping(new BigDecimal("100.00"));

            assertThat(shipping.describe()).isEqualTo("Econômico");
        }
    }
}
