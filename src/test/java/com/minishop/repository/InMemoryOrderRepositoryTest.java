package com.minishop.repository;

import com.minishop.model.Order;
import com.minishop.model.PaymentType;
import com.minishop.model.ShippingType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DisplayName("InMemoryOrderRepository")
public class InMemoryOrderRepositoryTest {

    private InMemoryOrderRepository createRepository() throws Exception {
        Constructor<InMemoryOrderRepository> constructor =
                InMemoryOrderRepository.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private Order createSampleOrder() {
        return new Order(
                null,
                LocalDateTime.now(),
                Collections.emptyList(),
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
        void shouldReturnSameSingletonInstance() throws Exception {
            InMemoryOrderRepository repo = createRepository();

            OrderRepository instance1 = repo.getInstance();
            OrderRepository instance2 = repo.getInstance();

            assertThat(instance1).isNotNull();
            assertThat(instance1).isSameAs(instance2);
        }
    }

    @Nested
    @DisplayName("Operations")
    class OperationsTests {

        @Test
        @DisplayName("saves an order and assigns a generated id")
        void shouldSaveOrderAndAssignId() throws Exception {
            InMemoryOrderRepository repo = createRepository();
            Order order = createSampleOrder();

            Order saved = repo.save(order);

            assertThat(saved).isSameAs(order);
            assertThat(saved.id).isNotNull().isNotEmpty();
        }

        @Test
        @DisplayName("finds a saved order by id")
        void shouldFindOrderById() throws Exception {
            InMemoryOrderRepository repo = createRepository();
            Order saved = repo.save(createSampleOrder());

            Optional<Order> found = repo.findById(saved.id);

            assertThat(found).isPresent();
            assertThat(found.get()).isSameAs(saved);
        }

        @Test
        @DisplayName("returns empty optional when order id is not found")
        void shouldReturnEmptyWhenOrderNotFound() throws Exception {
            InMemoryOrderRepository repo = createRepository();

            Optional<Order> found = repo.findById("non-existent-id");

            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("returns all saved orders")
        void shouldReturnAllSavedOrders() throws Exception {
            InMemoryOrderRepository repo = createRepository();
            Order order1 = repo.save(createSampleOrder());
            Order order2 = repo.save(createSampleOrder());

            List<Order> orders = repo.findAll();

            assertThat(orders).containsExactlyInAnyOrder(order1, order2);
        }

        @Test
        @DisplayName("returns an empty list when no orders are saved")
        void shouldReturnEmptyListWhenNoOrdersSaved() throws Exception {
            InMemoryOrderRepository repo = createRepository();

            List<Order> orders = repo.findAll();

            assertThat(orders).isEmpty();
        }

        @Test
        @DisplayName("returns a copy of the stored orders list")
        void shouldReturnCopyOfOrdersList() throws Exception {
            InMemoryOrderRepository repo = createRepository();
            repo.save(createSampleOrder());

            List<Order> orders = repo.findAll();
            orders.clear();

            assertThat(repo.findAll()).hasSize(1);
        }
    }
}
