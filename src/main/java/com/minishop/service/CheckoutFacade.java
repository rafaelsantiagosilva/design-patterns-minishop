package com.minishop.service;

import com.minishop.config.StoreConfig;
import com.minishop.exception.EmptyCartException;
import com.minishop.exception.InvalidOrderException;
import com.minishop.model.Cart;
import com.minishop.model.Order;
import com.minishop.model.PaymentType;
import com.minishop.model.ShippingType;
import com.minishop.repository.CsvOrderRepository;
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

/**
 * Facade that orchestrates the checkout process: validating the cart,
 * calculating payment adjustments and shipping costs, persisting the order,
 * and printing the receipt.
 */
public class CheckoutFacade {
    private final StoreConfig config;
    private final OrderRepository repository;
    private final InventoryService inventory;
    private final ReceiptPrinter printer;

    /**
     * Creates a checkout facade using the default {@link CsvOrderRepository},
     * standard output {@link ReceiptPrinter}, and {@link StoreConfig}.
     *
     * @param inventory the inventory service
     */
    public CheckoutFacade(InventoryService inventory) {
        this.inventory = inventory;
        this.repository = CsvOrderRepository.getInstance();
        this.printer = new ReceiptPrinter(System.out);
        this.config = StoreConfig.getInstance();
    }

    /**
     * Creates a checkout facade with explicit dependencies.
     *
     * @param config     the store configuration
     * @param repository the order repository used to persist orders
     * @param inventory  the inventory service
     * @param printer    the receipt printer
     */
    public CheckoutFacade(StoreConfig config, OrderRepository repository, InventoryService inventory, ReceiptPrinter printer) {
        this.inventory = inventory;
        this.repository = repository;
        this.printer = printer;
        this.config = config;
    }

    /**
     * Places an order with a single installment.
     *
     * @param cart         the shopping cart
     * @param paymentType  the chosen payment method
     * @param shippingType the chosen shipping method
     * @return the persisted {@link Order}
     * @throws EmptyCartException    if the cart is empty
     * @throws InvalidOrderException if the cart exceeds the maximum allowed item quantity
     */
    public Order placeOrder(Cart cart, PaymentType paymentType, ShippingType shippingType) {
        return this.placeOrder(cart, paymentType, shippingType, 1);
    }

    /**
     * Validates the cart, calculates payment and shipping totals, saves the order,
     * and prints its receipt.
     *
     * @param cart         the shopping cart
     * @param paymentType  the chosen payment method
     * @param shippingType the chosen shipping method
     * @param installments the number of installments (used for credit card payments)
     * @return the persisted {@link Order}
     * @throws EmptyCartException    if the cart is empty
     * @throws InvalidOrderException if the cart exceeds the maximum allowed item quantity
     */
    public Order placeOrder(Cart cart, PaymentType paymentType, ShippingType shippingType, int installments) {
        this.validateCart(cart);

        this.inventory.reserve(cart);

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