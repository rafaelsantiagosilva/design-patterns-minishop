package com.minishop.service;

import com.minishop.exception.OutOfStockException;
import com.minishop.model.Cart;
import com.minishop.model.CartItem;
import com.minishop.model.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service responsible for managing product stock levels and reserving inventory for carts.
 */
public class InventoryService {
    private Map<String, Integer> stock;

    /**
     * Creates an empty inventory service.
     */
    public InventoryService() {
        // TODO: uses a database, like a csv
        this.stock = new HashMap<String, Integer>();
    }

    /**
     * Adds stock for the given product. If the product already exists in the inventory,
     * its available quantity is increased by the specified amount.
     *
     * @param product  the product to add stock for
     * @param quantity the quantity to add
     */
    public void addStock(Product product, int quantity) {
        String id = product.id();
        if (stock.containsKey(id)) {
            stock.replace(id, stock.get(id) + quantity);
            return;
        }

        stock.put(id, quantity);
    }

    /**
     * Returns the available stock quantity for the given product ID.
     *
     * @param productId the ID of the product to check
     * @return the available quantity, or {@code 0} if the product is not in the inventory
     */
    public int available(String productId) {
        return stock.getOrDefault(productId, 0);
    }

    /**
     * Reserves stock for all items in the given cart.
     * Validates that every item has sufficient stock before deducting any quantities.
     *
     * @param cart the cart containing the items to reserve
     * @throws OutOfStockException if any item in the cart lacks sufficient stock
     */
    public void reserve(Cart cart) {
        List<CartItem> items = cart.getItems();
        for (var item : items) {
            int itemStock = this.available(item.product().id());
            if (itemStock - item.quantity() <= 0) throw new OutOfStockException(item.product().name());
        }

        for (var item : items) {
            String productId = item.product().id();
            stock.replace(
                    productId,
                    stock.get(productId) - item.quantity()
            );
        }
    }
}
