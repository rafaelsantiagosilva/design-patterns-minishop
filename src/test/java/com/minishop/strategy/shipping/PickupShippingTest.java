package com.minishop.strategy.shipping;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PickupShipping")
public class PickupShippingTest {

    @Nested
    @DisplayName("Shipping Calculation")
    class ShippingCalculationTests {

        @Test
        @DisplayName("returns the subtotal")
        void shouldReturnSubtotal() {
            PickupShipping shipping = new PickupShipping();

            BigDecimal cost = shipping.calculate(3, new BigDecimal("150.00"));

            assertThat(cost).isEqualByComparingTo("150.00");
        }

        @Test
        @DisplayName("returns zero when subtotal is zero")
        void shouldReturnZeroWhenSubtotalIsZero() {
            PickupShipping shipping = new PickupShipping();

            BigDecimal cost = shipping.calculate(0, BigDecimal.ZERO);

            assertThat(cost).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("Description")
    class DescriptionTests {

        @Test
        @DisplayName("returns the Pickup shipping description")
        void shouldReturnPickupDescription() {
            PickupShipping shipping = new PickupShipping();

            assertThat(shipping.describe()).isEqualTo("Retirada");
        }
    }
}
