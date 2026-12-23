package com.minishop.repository;

import com.minishop.config.StoreConfig;
import com.minishop.model.Order;

import java.util.*;

/**
 * In-memory implementation of {@link OrderRepository} backed by a {@link Map}.
 * <p>
 * Stores orders by their generated UUID and provides a singleton instance.
 */
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<String, Order> data;

    private static class Holder {
        public static final InMemoryOrderRepository INSTANCE = new InMemoryOrderRepository();
    }

    private InMemoryOrderRepository() {
        this.data = new HashMap<String, Order>();
    }

    /**
     * Returns the singleton {@link OrderRepository} instance.
     *
     * @return the singleton {@code InMemoryOrderRepository} instance
     */
    public static OrderRepository getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Saves an order in the in-memory store, assigning it a new random UUID.
     *
     * @param order the order to save
     * @return the saved order with its generated {@code id}
     */
    @Override
    public Order save(Order order) {
        order.id = UUID.randomUUID().toString();
        this.data.put(order.id, order);
        return order;
    }

    /**
     * Finds an order by its unique identifier.
     *
     * @param orderId the ID of the order to look up
     * @return an {@link Optional} containing the order if found, or empty otherwise
     */
    @Override
    public Optional<Order> findById(String orderId) {
        return Optional.ofNullable(
                data.getOrDefault(orderId, null)
        );
    }

    /**
     * Returns a list of all orders currently stored in the repository.
     *
     * @return a new {@link List} containing all stored orders
     */
    @Override
    public List<Order> findAll() {
        return new ArrayList<Order>(this.data.values());
    }
}
