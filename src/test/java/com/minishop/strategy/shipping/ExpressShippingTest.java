package com.minishop.strategy.shipping;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ExpressShipping")
public class ExpressShippingTest {

    @Nested
    @DisplayName("Shipping Calculation")
    class ShippingCalculationTests {

        @Test
        @DisplayName("calculates 2.00 per item")
        void shouldCalculateTwoPerItem() {
            ExpressShipping shipping = new ExpressShipping();

            BigDecimal cost = shipping.calculate(4, new BigDecimal("100.00"));

            assertThat(cost).isEqualByComparingTo("8.00");
        }

        @Test
        @DisplayName("returns zero when total items is zero")
        void shouldReturnZeroWhenTotalItemsIsZero() {
            ExpressShipping shipping = new ExpressShipping();

            BigDecimal cost = shipping.calculate(0, new BigDecimal("100.00"));

            assertThat(cost).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("Description")
    class DescriptionTests {

        @Test
        @DisplayName("returns the Express shipping description")
        void shouldReturnExpressDescription() {
            ExpressShipping shipping = new ExpressShipping();

            assertThat(shipping.describe()).isEqualTo("Expresso");
        }
    }
}
