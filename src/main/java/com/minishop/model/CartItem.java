package com.minishop.model;

import java.math.BigDecimal;

public record CartItem(
        Product product,
        int quantity
) {
    public BigDecimal subtotal() {
        return this.product.price().multiply(new BigDecimal(this.quantity));
    }

    public CartItem plus(CartItem item) {
        return new CartItem(item.product, item.quantity + this.quantity);
    }
}
