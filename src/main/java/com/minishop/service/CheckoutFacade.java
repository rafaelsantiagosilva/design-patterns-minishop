package com.minishop.service;

import com.minishop.config.StoreConfig;
import com.minishop.exception.EmptyCartException;
import com.minishop.exception.InvalidOrderException;
import com.minishop.model.Cart;
import com.minishop.model.Order;
import com.minishop.model.PaymentType;
import com.minishop.model.ShippingType;
import com.minishop.repository.OrderRepository;

public class CheckoutFacade {
    private StoreConfig config;
    private OrderRepository repository;
    private InventoryService inventory;
    private ReceiptPrinter printer;

    public CheckoutFacade(InventoryService inventory) {
        this.inventory = inventory;
        this.printer = new ReceiptPrinter(System.out);
        this.config = StoreConfig.getInstance();
    }


    public CheckoutFacade(StoreConfig config, OrderRepository repository, InventoryService inventory, ReceiptPrinter printer) {
        this.config = config;
        this.repository = repository;
        this.inventory = inventory;
        this.printer = printer;
    }

    public Order placeOrder(Cart cart, PaymentType paymentType, ShippingType shippingType) {
        this.validateCart(cart);
       return null;
    }


    public Order placeOrder(Cart cart, PaymentType paymentType, ShippingType shippingType, int installments) {
        return null;
    }

    private void validateCart(Cart cart) throws EmptyCartException, InvalidOrderException {
        if (cart.isEmpty()) throw new EmptyCartException();

        int maxQuantity = Integer.parseInt(this.config.get("order.max-items"));
        if (cart.totalQuantity() >= maxQuantity)
            throw new InvalidOrderException("[ERRO] O carrinho excedeu o limite de " + maxQuantity + " itens!");
    }
}