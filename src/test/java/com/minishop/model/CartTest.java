package com.minishop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Cart")
public class CartTest {

    @Nested
    @DisplayName("Operations")
    class OperationsTests {

        @Test
        @DisplayName("adds a product to the cart")
        void shouldAddProduct() {
            Cart cart = new Cart();
            cart.add(new Product("PROD-001", "Apple", new BigDecimal("1.99")), 1);
            assertThat(cart.getItems()).hasSize(1);
        }

        @Test
        @DisplayName("increases the quantity when adding an existing product")
        void shouldIncreaseQuantityWhenAddingExistingProduct() {
            Cart cart = new Cart();
            Product p = new Product("PROD-001", "Apple", new BigDecimal("1.99"));
            cart.add(p, 3);
            cart.add(p, 2);
            assertThat(cart.totalQuantity()).isEqualTo(5);
        }

        @Test
        @DisplayName("adds different products to the cart")
        void shouldAddDifferentProducts() {
            Cart cart = new Cart();
            Product p1 = new Product("PROD-001", "Apple", new BigDecimal("1.99"));
            Product p2 = new Product("PROD-002", "Potato", new BigDecimal("2.99"));

            cart.add(p1, 3);
            cart.add(p2, 2);

            assertThat(cart.getItems()).hasSize(2);
        }

        @Test
        @DisplayName("removes a product from the cart")
        void shouldRemoveProduct() {
            Cart cart = new Cart();
            Product p = new Product("PROD-001", "Apple", new BigDecimal("1.99"));

            cart.add(p, 1);
            cart.remove(p.id());

            assertThat(cart.getItems()).isEmpty();
        }

        @Test
        @DisplayName("returns a copy of the cart items")
        void shouldReturnCopyOfItems() {
            Cart cart = new Cart();

            Product product = new Product("PROD-001", "Apple", new BigDecimal("1.99"));
            cart.add(product, 2);

            List<CartItem> items = cart.getItems();

            items.clear();

            assertThat(cart.getItems()).hasSize(1);
        }

        @Test
        @DisplayName("does nothing when removing a non-existent product")
        void shouldDoNothingWhenRemovingNonExistentProduct() {
            Cart cart = new Cart();

            Product product = new Product("PROD-001", "Apple", new BigDecimal("1.99"));
            cart.add(product, 2);

            cart.remove("non-existent-id");

            assertThat(cart.getItems()).hasSize(1);
            assertThat(cart.totalQuantity()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Calculations")
    class CalculationsTests {

        @Test
        @DisplayName("calculates the subtotal of a single product")
        void shouldCalculateSubtotalOfSingleProduct() {
            Cart cart = new Cart();
            Product p = new Product("PROD-001", "Apple", new BigDecimal("1.99"));
            cart.add(p, 3);
            cart.add(p, 2);

            BigDecimal subtotal = cart.subtotal();
            assertThat(subtotal).isEqualTo("9.95");
        }

        @Test
        @DisplayName("calculates the subtotal of multiple products")
        void shouldCalculateSubtotalOfMultipleProducts() {
            Cart cart = new Cart();
            Product p1 = new Product("PROD-001", "Apple", new BigDecimal("1.99"));
            Product p2 = new Product("PROD-002", "Potato", new BigDecimal("2.99"));

            cart.add(p1, 3);
            cart.add(p2, 2);

            BigDecimal subtotal = cart.subtotal();
            assertThat(subtotal).isEqualTo("11.95");
        }

        @Test
        @DisplayName("returns zero as subtotal when the cart is empty")
        void shouldReturnZeroSubtotalWhenCartIsEmpty() {
            Cart cart = new Cart();
            assertThat(cart.subtotal()).isZero();
        }

        @Test
        @DisplayName("calculates the total quantity of all products")
        void shouldCalculateTotalQuantity() {
            Cart cart = new Cart();
            Product p1 = new Product("PROD-001", "Apple", new BigDecimal("1.99"));
            Product p2 = new Product("PROD-002", "Potato", new BigDecimal("2.99"));

            cart.add(p1, 3);
            cart.add(p2, 2);

            assertThat(cart.totalQuantity()).isEqualTo(5);
        }

        @Test
        @DisplayName("returns zero as total quantity when the cart is empty")
        void shouldReturnZeroTotalQuantityWhenCartIsEmpty() {
            Cart cart = new Cart();
            assertThat(cart.totalQuantity()).isZero();
        }
    }

    @Nested
    @DisplayName("State")
    class StateTests {

        @Test
        @DisplayName("returns true when the cart is empty")
        void shouldReturnTrueWhenCartIsEmpty() {
            Cart cart = new Cart();
            assertThat(cart.isEmpty()).isTrue();
        }

        @Test
        @DisplayName("returns false when the cart has products")
        void shouldReturnFalseWhenCartHasProducts() {
            Cart cart = new Cart();
            cart.add(new Product("PROD-001", "Apple", new BigDecimal("1.99")), 1);
            assertThat(cart.isEmpty()).isFalse();
        }

        @Test
        @DisplayName("returns true after removing all products")
        void shouldReturnTrueAfterRemovingAllProducts() {
            Cart cart = new Cart();
            cart.add(new Product("PROD-001", "Apple", new BigDecimal("1.99")), 999);
            cart.remove("PROD-001");
            assertThat(cart.isEmpty()).isTrue();
        }
    }
}
