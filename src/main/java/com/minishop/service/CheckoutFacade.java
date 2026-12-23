package com.minishop.service;

import com.minishop.config.StoreConfig;
import com.minishop.exception.EmptyCartException;
import com.minishop.exception.InvalidOrderException;
import com.minishop.model.Cart;
import com.minishop.model.Order;
import com.minishop.model.PaymentType;
import com.minishop.model.ShippingType;
import com.minishop.repository.CsvOrderRepository;
import com.minishop.repository.InMemoryOrderRepository;
import com.minishop.repository.OrderRepository;
import com.minishop.strategy.payment.BoletoPayment;
import com.minishop.strategy.payment.CreditCardPayment;
import com.minishop.strategy.payment.PaymentStrategy;
import com.minishop.strategy.payment.PixPayment;
import com.minishop.strategy.shipping.EconomyShipping;
import com.minishop.strategy.shipping.ExpressShipping;
import com.minishop.strategy.shipping.PickupShipping;
import com.minishop.strategy.shipping.ShippingStrategy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CheckoutFacade {
    private final StoreConfig config;
    private final OrderRepository repository;
    private final InventoryService inventory;
    private final ReceiptPrinter printer;

    public CheckoutFacade(InventoryService inventory) {
        this.inventory = inventory;
        this.repository = CsvOrderRepository.getInstance();
        this.printer = new ReceiptPrinter(System.out);
        this.config = StoreConfig.getInstance();
    }


    public CheckoutFacade(StoreConfig config, OrderRepository repository, InventoryService inventory, ReceiptPrinter printer) {
        this.inventory = inventory;
        this.repository = repository;
        this.printer = printer;
        this.config = config;
    }

    public Order placeOrder(Cart cart, PaymentType paymentType, ShippingType shippingType) {
        return this.placeOrder(cart, paymentType, shippingType, 1);
    }


    public Order placeOrder(Cart cart, PaymentType paymentType, ShippingType shippingType, int installments) {
        this.validateCart(cart);
        BigDecimal subtotal = cart.subtotal();

        PaymentStrategy paymentStrategy = this.paymentFor(paymentType, installments);
        BigDecimal paymentAdjustment = subtotal.subtract(
                paymentStrategy.calculateTotal(subtotal)
        );

        ShippingStrategy shippingStrategy = this.shippingFor(shippingType);
        BigDecimal shippingCost = shippingStrategy.calculate(
                cart.totalQuantity(),
                subtotal.add(paymentAdjustment)
        );

        final Order orderToSave = new Order(
                "",
                LocalDateTime.now(),
                cart.getItems(),
                paymentType,
                installments,
                shippingType,
                subtotal,
                paymentAdjustment,
                shippingCost,
                subtotal.add(paymentAdjustment).add(shippingCost)
        );

        final Order savedOrder = this.repository.save(orderToSave);
        this.printer.print(savedOrder);

        return savedOrder;
    }

    private void validateCart(Cart cart) throws EmptyCartException, InvalidOrderException {
        if (cart.isEmpty()) throw new EmptyCartException();

        int maxQuantity = Integer.parseInt(this.config.get("order.max-items"));
        if (cart.totalQuantity() >= maxQuantity)
            throw new InvalidOrderException("[ERRO] O carrinho excedeu o limite de " + maxQuantity + " itens!");
    }

    private PaymentStrategy paymentFor(PaymentType paymentType, int installments) {
        return switch (paymentType) {
            case PIX -> new PixPayment();
            case CREDIT_CARD -> new CreditCardPayment(installments);
            case BOLETO -> new BoletoPayment();
        };
    }

    private ShippingStrategy shippingFor(ShippingType shippingType) {
        return switch (shippingType) {
            case PICKUP -> new PickupShipping();
            case EXPRESS -> new ExpressShipping();
            case ECONOMY -> new EconomyShipping(
                    new BigDecimal(this.config.get("shipping.free-threshold"))
            );
        };
    }
}