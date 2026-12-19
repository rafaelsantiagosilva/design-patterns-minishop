package com.minishop.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cart {
    private final Map<String, CartItem> items;

    public Cart() {
        this.items = new HashMap<String, CartItem>();
    }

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

    public void remove(String productId) {
        this.items.remove(productId);
    }

    public List<CartItem> getItems() {
        return new ArrayList<CartItem>(this.items.values());
    }

    public BigDecimal subtotal() {
        List<CartItem> items = this.getItems();
        return items.stream()
                .map(i -> i.subtotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int totalQuantity() {
        List<CartItem> items = this.getItems();
        return items.stream()
                .mapToInt(i -> i.quantity())
                .sum();
    }

    public boolean isEmpty() {
        return this.totalQuantity() == 0;
    }
}
