package com.minishop.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a shopping cart that holds {@link CartItem} entries keyed by product ID.
 */
public class Cart {
    private final Map<String, CartItem> items;

    /**
     * Creates an empty shopping cart.
     */
    public Cart() {
        this.items = new HashMap<String, CartItem>();
    }

    /**
     * Adds a product with the specified quantity to the cart.
     * If the product is already in the cart, its quantity is increased.
     *
     * @param product  the product to add
     * @param quantity the quantity to add
     */
    public void add(Product product, int quantity) {
        if (this.items.containsKey(product.id())) {
            this.items.replace(
                    product.id(),
                    this.items.get(product.id()).plus(
                            new CartItem(product, quantity)
                    )
            );
            return;
        }

        this.items.put(product.id(), new CartItem(product, quantity));
    }

    /**
     * Removes the item with the given product ID from the cart.
     *
     * @param productId the ID of the product to remove
     */
    public void remove(String productId) {
        this.items.remove(productId);
    }

    /**
     * Returns a list of all items currently in the cart.
     *
     * @return a new {@link List} containing the cart items
     */
    public List<CartItem> getItems() {
        return new ArrayList<CartItem>(this.items.values());
    }

    /**
     * Calculates the total price of all items in the cart before any discounts or taxes.
     *
     * @return the subtotal as a {@link BigDecimal}
     */
    public BigDecimal subtotal() {
        List<CartItem> items = this.getItems();
        return items.stream()
                .map(i -> i.subtotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Returns the total quantity of all items in the cart.
     *
     * @return the sum of quantities across all cart items
     */
    public int totalQuantity() {
        List<CartItem> items = this.getItems();
        return items.stream()
                .mapToInt(i -> i.quantity())
                .sum();
    }

    /**
     * Checks whether the cart contains no items.
     *
     * @return {@code true} if the total quantity is zero, {@code false} otherwise
     */
    public boolean isEmpty() {
        return this.totalQuantity() == 0;
    }
}
