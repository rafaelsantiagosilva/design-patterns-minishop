package com.minishop.repository;

import com.minishop.model.CartItem;
import com.minishop.model.Order;
import com.minishop.model.PaymentType;
import com.minishop.model.Product;
import com.minishop.model.ShippingType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DisplayName("CsvOrderRepository")
public class CsvOrderRepositoryTest {

    @TempDir
    Path tempDir;

    private CsvOrderRepository createRepository() {
        return new CsvOrderRepository(tempDir.resolve("orders.csv"));
    }

    private Order createOrderWithItems(List<CartItem> items) {
        return new Order(
                null,
                LocalDateTime.of(2026, 12, 23, 13, 30, 0),
                items,
                PaymentType.PIX,
                1,
                ShippingType.PICKUP,
                new BigDecimal("100.00"),
                BigDecimal.ZERO,
                new BigDecimal("10.00"),
                new BigDecimal("110.00")
        );
    }

    @Nested
    @DisplayName("Singleton")
    class SingletonTests {

        @Test
        @DisplayName("returns the same singleton instance")
        void shouldReturnSameSingletonInstance() {
            OrderRepository instance1 = CsvOrderRepository.getInstance();
            OrderRepository instance2 = CsvOrderRepository.getInstance();

            assertThat(instance1).isNotNull();
            assertThat(instance1).isSameAs(instance2);
        }
    }

    @Nested
    @DisplayName("Operations")
    class OperationsTests {

        @Test
        @DisplayName("saves an order and assigns a generated id")
        void shouldSaveOrderAndAssignId() {
            CsvOrderRepository repo = createRepository();
            Order order = createOrderWithItems(Collections.emptyList());

            Order saved = repo.save(order);

            assertThat(saved).isSameAs(order);
            assertThat(saved.id).isNotNull().isNotEmpty();
        }

        @Test
        @DisplayName("saves and reloads an order with multiple items")
        void shouldSaveAndReloadOrderWithItems() {
            CsvOrderRepository repo = createRepository();
            Product p1 = new Product("PROD-001", "Apple", new BigDecimal("1.99"));
            Product p2 = new Product("PROD-002", "Potato", new BigDecimal("2.99"));
            Order order = createOrderWithItems(List.of(new CartItem(p1, 3), new CartItem(p2, 2)));

            Order saved = repo.save(order);
            List<Order> loaded = repo.findAll();

            assertThat(loaded).hasSize(1);
            Order reloaded = loaded.get(0);
            assertThat(reloaded.id).isEqualTo(saved.id);
            assertThat(reloaded.paymentType).isEqualTo(PaymentType.PIX);
            assertThat(reloaded.shippingType).isEqualTo(ShippingType.PICKUP);
            assertThat(reloaded.total).isEqualByComparingTo("110.00");
            assertThat(reloaded.items).hasSize(2);
            assertThat(reloaded.items.get(0).product().name()).isEqualTo("Apple");
            assertThat(reloaded.items.get(0).quantity()).isEqualTo(3);
            assertThat(reloaded.items.get(1).product().name()).isEqualTo("Potato");
            assertThat(reloaded.items.get(1).quantity()).isEqualTo(2);
        }

        @Test
        @DisplayName("saves and reloads an order without items")
        void shouldSaveAndReloadOrderWithoutItems() {
            CsvOrderRepository repo = createRepository();
            Order saved = repo.save(createOrderWithItems(Collections.emptyList()));

            List<Order> loaded = repo.findAll();

            assertThat(loaded).hasSize(1);
            assertThat(loaded.get(0).id).isEqualTo(saved.id);
            assertThat(loaded.get(0).items).isEmpty();
        }

        @Test
        @DisplayName("finds a saved order by id")
        void shouldFindOrderById() {
            CsvOrderRepository repo = createRepository();
            Order saved = repo.save(createOrderWithItems(Collections.emptyList()));

            Optional<Order> found = repo.findById(saved.id);

            assertThat(found).isPresent();
            assertThat(found.get().id).isEqualTo(saved.id);
        }

        @Test
        @DisplayName("returns empty optional when order id is not found")
        void shouldReturnEmptyWhenOrderNotFound() {
            CsvOrderRepository repo = createRepository();
            repo.save(createOrderWithItems(Collections.emptyList()));

            Optional<Order> found = repo.findById("non-existent-id");

            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("returns all saved orders in insertion order")
        void shouldReturnAllSavedOrdersInOrder() {
            CsvOrderRepository repo = createRepository();
            Order first = repo.save(createOrderWithItems(Collections.emptyList()));
            Order second = repo.save(createOrderWithItems(Collections.emptyList()));

            List<Order> orders = repo.findAll();

            assertThat(orders).extracting(o -> o.id).containsExactly(first.id, second.id);
        }

        @Test
        @DisplayName("returns an empty list when the csv file does not exist")
        void shouldReturnEmptyListWhenFileDoesNotExist() {
            CsvOrderRepository repo = createRepository();

            List<Order> orders = repo.findAll();

            assertThat(orders).isEmpty();
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCasesTests {

        @Test
        @DisplayName("escapes and unescapes commas and quotes in product names")
        void shouldEscapeSpecialCsvCharactersInProductName() {
            CsvOrderRepository repo = createRepository();
            Product special = new Product("PROD-003", "Apple, \"Red\" Deluxe", new BigDecimal("5.50"));
            repo.save(createOrderWithItems(List.of(new CartItem(special, 1))));

            List<Order> loaded = repo.findAll();

            assertThat(loaded).hasSize(1);
            assertThat(loaded.get(0).items.get(0).product().name())
                    .isEqualTo("Apple, \"Red\" Deluxe");
        }

        @Test
        @DisplayName("throws IllegalStateException when a csv record has invalid column count")
        void shouldThrowWhenCsvRecordIsInvalid() throws IOException {
            Path file = tempDir.resolve("orders.csv");
            Files.writeString(file, "orderId,createdAt\nbad,row\n", StandardCharsets.UTF_8);
            CsvOrderRepository repo = new CsvOrderRepository(file);

            assertThatThrownBy(repo::findAll)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Invalid CSV record");
        }
    }
}
