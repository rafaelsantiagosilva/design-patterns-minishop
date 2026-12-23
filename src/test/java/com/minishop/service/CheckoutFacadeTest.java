package com.minishop.service;

import com.minishop.config.StoreConfig;
import com.minishop.exception.EmptyCartException;
import com.minishop.exception.InvalidOrderException;
import com.minishop.exception.OutOfStockException;
import com.minishop.model.Cart;
import com.minishop.model.Order;
import com.minishop.model.PaymentType;
import com.minishop.model.Product;
import com.minishop.model.ShippingType;
import com.minishop.repository.OrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("CheckoutFacade")
public class CheckoutFacadeTest {

    private static class StubOrderRepository implements OrderRepository {
        private final List<Order> saved = new ArrayList<>();

        @Override
        public Order save(Order order) {
            order.id = UUID.randomUUID().toString();
            saved.add(order);
            return order;
        }

        @Override
        public Optional<Order> findById(String orderId) {
            return saved.stream().filter(o -> o.id.equals(orderId)).findFirst();
        }

        @Override
        public List<Order> findAll() {
            return new ArrayList<>(saved);
        }
    }

    private CheckoutFacade createFacade(StubOrderRepository repository, InventoryService inventory, ByteArrayOutputStream output) {
        return new CheckoutFacade(
                StoreConfig.getInstance(),
                repository,
                inventory,
                new ReceiptPrinter(new PrintStream(output, true, StandardCharsets.UTF_8))
        );
    }

    private Cart createCart(BigDecimal price, int quantity) {
        Cart cart = new Cart();
        cart.add(new Product("PROD-001", "Apple", price), quantity);
        return cart;
    }

    private InventoryService createInventoryWithStock(int quantity) {
        InventoryService inventory = new InventoryService();
        inventory.addStock(new Product("PROD-001", "Apple", new BigDecimal("1.00")), quantity + 1);
        return inventory;
    }

    @Nested
    @DisplayName("Validation")
    class ValidationTests {

        @Test
        @DisplayName("throws EmptyCartException when cart is empty")
        void shouldThrowWhenCartIsEmpty() {
            CheckoutFacade facade = createFacade(new StubOrderRepository(), new InventoryService(), new ByteArrayOutputStream());
            Cart emptyCart = new Cart();

            assertThatThrownBy(() -> facade.placeOrder(emptyCart, PaymentType.PIX, ShippingType.ECONOMY))
                    .isInstanceOf(EmptyCartException.class);
        }

        @Test
        @DisplayName("throws InvalidOrderException when cart reaches or exceeds max items")
        void shouldThrowWhenCartExceedsMaxItems() {
            int maxItems = Integer.parseInt(StoreConfig.getInstance().get("order.max-items"));
            CheckoutFacade facade = createFacade(new StubOrderRepository(), createInventoryWithStock(maxItems), new ByteArrayOutputStream());
            Cart cart = createCart(new BigDecimal("1.00"), maxItems);

            assertThatThrownBy(() -> facade.placeOrder(cart, PaymentType.PIX, ShippingType.ECONOMY))
                    .isInstanceOf(InvalidOrderException.class)
                    .hasMessageContaining(String.valueOf(maxItems));
        }

        @Test
        @DisplayName("throws OutOfStockException when inventory is insufficient")
        void shouldThrowWhenOutOfStock() {
            CheckoutFacade facade = createFacade(new StubOrderRepository(), new InventoryService(), new ByteArrayOutputStream());
            Cart cart = createCart(new BigDecimal("10.00"), 1);

            assertThatThrownBy(() -> facade.placeOrder(cart, PaymentType.PIX, ShippingType.ECONOMY))
                    .isInstanceOf(OutOfStockException.class);
        }
    }

    @Nested
    @DisplayName("Order Placement")
    class OrderPlacementTests {

        @Test
        @DisplayName("places an order, reserves stock, persists it, and prints the receipt")
        void shouldPlaceOrderPersistAndPrintReceipt() {
            StubOrderRepository repository = new StubOrderRepository();
            InventoryService inventory = createInventoryWithStock(2);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            CheckoutFacade facade = createFacade(repository, inventory, output);
            Cart cart = createCart(new BigDecimal("50.00"), 2);

            Order order = facade.placeOrder(cart, PaymentType.PIX, ShippingType.EXPRESS);

            assertThat(order.id).isNotNull().isNotEmpty();
            assertThat(inventory.available("PROD-001")).isEqualTo(1);
            assertThat(repository.findAll()).containsExactly(order);
            assertThat(output.toString(StandardCharsets.UTF_8)).contains("MINISHOP - RECIBO");
        }

        @Test
        @DisplayName("defaults to 1 installment when installments parameter is omitted")
        void shouldDefaultToOneInstallment() {
            CheckoutFacade facade = createFacade(new StubOrderRepository(), createInventoryWithStock(1), new ByteArrayOutputStream());
            Cart cart = createCart(new BigDecimal("50.00"), 1);

            Order order = facade.placeOrder(cart, PaymentType.CREDIT_CARD, ShippingType.ECONOMY);

            assertThat(order.installments).isEqualTo(1);
            assertThat(order.paymentAdjustment).isEqualByComparingTo("0.00");
        }

        @Test
        @DisplayName("calculates express shipping based on total item quantity")
        void shouldCalculateExpressShipping() {
            CheckoutFacade facade = createFacade(new StubOrderRepository(), createInventoryWithStock(3), new ByteArrayOutputStream());
            Cart cart = createCart(new BigDecimal("10.00"), 3);

            Order order = facade.placeOrder(cart, PaymentType.CREDIT_CARD, ShippingType.EXPRESS, 2);

            assertThat(order.subtotal).isEqualByComparingTo("30.00");
            assertThat(order.shippingCost).isEqualByComparingTo("6.00");
            assertThat(order.total).isEqualByComparingTo("36.00");
        }

        @Test
        @DisplayName("applies free economy shipping when adjusted subtotal exceeds threshold")
        void shouldApplyFreeEconomyShippingAboveThreshold() {
            CheckoutFacade facade = createFacade(new StubOrderRepository(), createInventoryWithStock(1), new ByteArrayOutputStream());
            BigDecimal threshold = new BigDecimal(StoreConfig.getInstance().get("shipping.free-threshold"));
            Cart cart = createCart(threshold.add(new BigDecimal("10.00")), 1);

            Order order = facade.placeOrder(cart, PaymentType.CREDIT_CARD, ShippingType.ECONOMY, 1);

            assertThat(order.shippingCost).isEqualByComparingTo("0.00");
        }
    }
}
