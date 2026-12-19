
package com.minishop.service;

import com.minishop.exception.OutOfStockException;
import com.minishop.model.Cart;
import com.minishop.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@DisplayName("InventoryService")
public class InventoryServiceTest {

    @Nested
    @DisplayName("Stock Management")
    class StockManagementTests {

        @Test
        @DisplayName("adds stock for a new product")
        void shouldAddStockForNewProduct() {
            InventoryService inventory = new InventoryService();
            Product product = new Product("p1", "Keyboard", new BigDecimal("50.00"));

            inventory.addStock(product, 10);

            assertThat(inventory.available("p1")).isEqualTo(10);
        }

        @Test
        @DisplayName("increases stock when adding an existing product")
        void shouldIncreaseStockForExistingProduct() {
            InventoryService inventory = new InventoryService();
            Product product = new Product("p1", "Keyboard", new BigDecimal("50.00"));

            inventory.addStock(product, 10);
            inventory.addStock(product, 5);

            assertThat(inventory.available("p1")).isEqualTo(15);
        }
    }

    @Nested
    @DisplayName("Availability")
    class AvailabilityTests {

        @Test
        @DisplayName("returns the available stock for an existing product")
        void shouldReturnAvailableStock() {
            InventoryService inventory = new InventoryService();
            Product product = new Product("p1", "Keyboard", new BigDecimal("50.00"));
            inventory.addStock(product, 8);

            assertThat(inventory.available("p1")).isEqualTo(8);
        }

        @Test
        @DisplayName("returns zero when the product does not exist in inventory")
        void shouldReturnZeroForNonExistentProduct() {
            InventoryService inventory = new InventoryService();

            assertThat(inventory.available("unknown")).isZero();
        }
    }

    @Nested
    @DisplayName("Reservation")
    class ReservationTests {

        @Test
        @DisplayName("reserves stock successfully")
        void shouldReserveStock() {
            InventoryService inventory = new InventoryService();
            Product product = new Product("p1", "Keyboard", new BigDecimal("50.00"));
            inventory.addStock(product, 10);

            Cart cart = new Cart();
            cart.add(product, 3);

            assertThatCode(() -> inventory.reserve(cart)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("decreases stock according to the cart item quantities")
        void shouldDecreaseStockAccordingToCartQuantities() {
            InventoryService inventory = new InventoryService();
            Product p1 = new Product("p1", "Keyboard", new BigDecimal("50.00"));
            Product p2 = new Product("p2", "Mouse", new BigDecimal("25.00"));
            inventory.addStock(p1, 10);
            inventory.addStock(p2, 5);

            Cart cart = new Cart();
            cart.add(p1, 3);
            cart.add(p2, 2);

            inventory.reserve(cart);

            assertThat(inventory.available("p1")).isEqualTo(7);
            assertThat(inventory.available("p2")).isEqualTo(3);
        }

        @Test
        @DisplayName("throws OutOfStockException when there is insufficient stock")
        void shouldThrowExceptionWhenStockIsInsufficient() {
            InventoryService inventory = new InventoryService();
            Product product = new Product("p1", "Keyboard", new BigDecimal("50.00"));
            inventory.addStock(product, 2);

            Cart cart = new Cart();
            cart.add(product, 5);

            assertThatThrownBy(() -> inventory.reserve(cart))
                    .isInstanceOf(OutOfStockException.class)
                    .hasMessageContaining("Keyboard");
        }

        @Test
        @DisplayName("does not reserve any items when one product has insufficient stock")
        void shouldNotReserveAnyItemsWhenOneProductHasInsufficientStock() {
            InventoryService inventory = new InventoryService();
            Product p1 = new Product("p1", "Keyboard", new BigDecimal("50.00"));
            Product p2 = new Product("p2", "Mouse", new BigDecimal("25.00"));
            inventory.addStock(p1, 10);
            inventory.addStock(p2, 2);

            Cart cart = new Cart();
            cart.add(p1, 3);
            cart.add(p2, 5);

            assertThatThrownBy(() -> inventory.reserve(cart))
                    .isInstanceOf(OutOfStockException.class);

            assertThat(inventory.available("p1")).isEqualTo(10);
            assertThat(inventory.available("p2")).isEqualTo(2);
        }

        @Test
        @DisplayName("does not change stock when reserving an empty cart")
        void shouldNotChangeStockWhenCartIsEmpty() {
            InventoryService inventory = new InventoryService();
            Product product = new Product("p1", "Keyboard", new BigDecimal("50.00"));
            inventory.addStock(product, 10);

            Cart cart = new Cart();
            inventory.reserve(cart);

            assertThat(inventory.available("p1")).isEqualTo(10);
        }
    }
}
