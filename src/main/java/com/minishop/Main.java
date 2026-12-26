package com.minishop;

import com.minishop.config.StoreConfig;
import com.minishop.exception.EmptyCartException;
import com.minishop.exception.InvalidOrderException;
import com.minishop.exception.OutOfStockException;
import com.minishop.model.Cart;
import com.minishop.model.PaymentType;
import com.minishop.model.Product;
import com.minishop.model.ShippingType;
import com.minishop.service.CheckoutFacade;
import com.minishop.service.InventoryService;

import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {
        Product mouse    = new Product("P001", "Mouse Gamer",      new BigDecimal("120.00"));
        Product keyboard = new Product("P002", "Teclado Mecânico", new BigDecimal("250.00"));
        Product headset  = new Product("P003", "Headset",          new BigDecimal("180.00"));
        Product webcam   = new Product("P004", "Webcam Full HD",   new BigDecimal("220.00"));
        Product cable    = new Product("P005", "Cabo HDMI",        new BigDecimal("25.00"));

        InventoryService inventory = new InventoryService();
        inventory.addStock(mouse, 10);
        inventory.addStock(keyboard, 5);
        inventory.addStock(headset, 3);
        inventory.addStock(webcam, 2);
        inventory.addStock(cable, 20);

        CheckoutFacade checkout = new CheckoutFacade(inventory);

        boolean sameInstance = StoreConfig.getInstance() == StoreConfig.getInstance();
        System.out.println("StoreConfig.getInstance() == StoreConfig.getInstance() -> " + sameInstance);

        runScenario("Cenário 1: Pix + frete econômico", () -> {
            Cart cart = new Cart();
            cart.add(mouse, 1);
            cart.add(cable, 2);
            checkout.placeOrder(cart, PaymentType.PIX, ShippingType.ECONOMY);
        });

        runScenario("Cenário 2: Cartão em 5x + frete expresso", () -> {
            Cart cart = new Cart();
            cart.add(keyboard, 1);
            cart.add(headset, 1);
            checkout.placeOrder(cart, PaymentType.CREDIT_CARD, ShippingType.EXPRESS, 5);
        });

        runScenario("Cenário 3: Falha controlada (estoque insuficiente)", () -> {
            Cart cart = new Cart();
            cart.add(webcam, 5);
            checkout.placeOrder(cart, PaymentType.PIX, ShippingType.PICKUP);
        });

        runScenario("Extra 1: Carrinho vazio", () ->
                checkout.placeOrder(new Cart(), PaymentType.BOLETO, ShippingType.PICKUP));

        runScenario("Extra 2: Exatamente no limite (10 itens) deve PASSAR", () -> {
            Cart cart = new Cart();
            cart.add(cable, 10);
            checkout.placeOrder(cart, PaymentType.BOLETO, ShippingType.PICKUP);
        });

        runScenario("Extra 3: Acima do limite (11 itens) deve FALHAR", () -> {
            Cart cart = new Cart();
            cart.add(cable, 11);
            checkout.placeOrder(cart, PaymentType.BOLETO, ShippingType.PICKUP);
        });
    }

    private static void runScenario(String title, Runnable scenario) {
        System.out.println();
        System.out.println("=== " + title + " ===");
        try {
            scenario.run();
        } catch (EmptyCartException | OutOfStockException | InvalidOrderException e) {
            System.out.println(e.getMessage());
        }
    }
}