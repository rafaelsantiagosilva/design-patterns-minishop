package com.minishop.repository;

import com.minishop.model.CartItem;
import com.minishop.model.Order;
import com.minishop.model.PaymentType;
import com.minishop.model.Product;
import com.minishop.model.ShippingType;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * CSV implementation of {@link OrderRepository}, backed by {@code orders.csv}.
 * <p>
 * The file holds one line per order item; order columns are repeated on each line.
 * An order without items takes a single line with empty item columns.
 */
public class CsvOrderRepository implements OrderRepository {

    private static final String HEADER = "orderId,createdAt,paymentType,installments,shippingType,"
            + "subtotal,paymentAdjustment,shippingCost,total,"
            + "productId,productName,productPrice,quantity";
    private static final int COLUMNS = 13;

    private final Path file;

    private static class Holder {
        private static final CsvOrderRepository INSTANCE =
                new CsvOrderRepository(Path.of("data", "orders.csv"));
    }

    CsvOrderRepository(Path file) {
        this.file = file;
    }

    /**
     * Returns the singleton {@link OrderRepository} instance.
     */
    public static OrderRepository getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Appends the order to the CSV file, assigning it a new random UUID.
     */
    @Override
    public synchronized Order save(Order order) {
        String id = UUID.randomUUID().toString();
        StringBuilder csv = new StringBuilder();

        try {
            if (Files.notExists(this.file) || Files.size(this.file) == 0) {
                csv.append(HEADER).append('\n');
            }

            if (order.items.isEmpty()) {
                appendLine(csv, id, order, null);
            } else {
                for (CartItem item : order.items) {
                    appendLine(csv, id, order, item);
                }
            }

            Files.writeString(this.file, csv, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save order to " + this.file, e);
        }

        order.id = id;
        return order;
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return findAll().stream()
                .filter(order -> order.id.equals(orderId))
                .findFirst();
    }

    /**
     * Returns all orders, in the order in which they were saved.
     */
    @Override
    public synchronized List<Order> findAll() {
        if (Files.notExists(this.file)) {
            return new ArrayList<>();
        }

        String content;
        try {
            content = Files.readString(this.file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + this.file, e);
        }

        Map<String, Order> orders = new LinkedHashMap<>();
        List<List<String>> rows = parse(content);

        // Row 0 is the header
        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            if (row.size() != COLUMNS) {
                throw new IllegalStateException("Invalid CSV record " + (i + 1) + " in " + this.file);
            }

            Order order = orders.computeIfAbsent(row.get(0), id -> toOrder(row));

            if (!row.get(9).isEmpty()) {
                Product product = new Product(row.get(9), row.get(10), new BigDecimal(row.get(11)));
                order.items.add(new CartItem(product, Integer.parseInt(row.get(12))));
            }
        }

        return new ArrayList<>(orders.values());
    }

    private static Order toOrder(List<String> row) {
        return new Order(
                row.get(0),
                LocalDateTime.parse(row.get(1)),
                new ArrayList<>(),
                PaymentType.valueOf(row.get(2)),
                Integer.parseInt(row.get(3)),
                ShippingType.valueOf(row.get(4)),
                new BigDecimal(row.get(5)),
                new BigDecimal(row.get(6)),
                new BigDecimal(row.get(7)),
                new BigDecimal(row.get(8))
        );
    }

    private static void appendLine(StringBuilder csv, String id, Order order, CartItem item) {
        Product product = item == null ? null : item.product();

        csv.append(String.join(",",
                id,
                order.createdAt.toString(),
                order.paymentType.name(),
                String.valueOf(order.installments),
                order.shippingType.name(),
                order.subtotal.toPlainString(),
                order.paymentAdjustment.toPlainString(),
                order.shippingCost.toPlainString(),
                order.total.toPlainString(),
                product == null ? "" : escape(product.id()),
                product == null ? "" : escape(product.name()),
                product == null ? "" : product.price().toPlainString(),
                item == null ? "" : String.valueOf(item.quantity())
        )).append('\n');
    }

    /** Quotes a field if it contains a comma, a quote or a line break. */
    private static String escape(String value) {
        if (value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /** Splits CSV content into records, respecting quoted fields. */
    private static List<List<String>> parse(String content) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);

            if (quoted) {
                if (c != '"') {
                    field.append(c);
                } else if (i + 1 < content.length() && content.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = false;
                }
            } else if (c == '"') {
                quoted = true;
            } else if (c == ',') {
                row.add(field.toString());
                field.setLength(0);
            } else if (c == '\n') {
                row.add(field.toString());
                field.setLength(0);
                rows.add(row);
                row = new ArrayList<>();
            } else if (c != '\r') {
                field.append(c);
            }
        }

        // Last record without a trailing line break
        if (!row.isEmpty() || field.length() > 0) {
            row.add(field.toString());
            rows.add(row);
        }

        return rows;
    }
}