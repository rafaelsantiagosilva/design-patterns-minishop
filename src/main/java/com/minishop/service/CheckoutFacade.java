package com.minishop.service;

import com.minishop.config.StoreConfig;
import com.minishop.repository.OrderRepository;

public class CheckoutFacade {
    private StoreConfig config;
    private OrderRepository repository;
    private InventoryService inventory;
    private ReceiptPrinter printer;

    public CheckoutFacade(InventoryService inventory) {
        this.inventory = inventory;
        this.printer = new ReceiptPrinter();
    }


    public CheckoutFacade(StoreConfig config, OrderRepository repository, InventoryService inventory, ReceiptPrinter printer) {
        this.config = config;
        this.repository = repository;
        this.inventory = inventory;
        this.printer = printer;
    }
}
