package com.minishop.repository;

import com.minishop.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    public Order save(Order order);

    public Optional<Order> findById(String orderId);

    public List<Order> findAll();
}
