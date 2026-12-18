
package com.minishop.service;

import com.minishop.model.Order;
import com.minishop.model.CartItem;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formats and prints order receipts.
 */
public class ReceiptPrinter {
    private final PrintStream out;

    private static final int WIDTH = 46;
    private static final Locale LOCALE = Locale.forLanguageTag("pt-BR");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * @param out the output stream where receipts will be printed
     */
    public ReceiptPrinter(PrintStream out) {
        this.out = out;
    }

    /**
     * Formats an order into a receipt string.
     *
     * @param order the order to format
     * @return the formatted receipt
     */
    public String format(Order order) {
        StringBuilder receipt = new StringBuilder();

        String separator = "=" .repeat(WIDTH);
        String divider = "-" .repeat(WIDTH);

        receipt.append(separator).append("\n");
        receipt.append(center("MINISHOP - RECIBO")).append("\n");
        receipt.append(separator).append("\n");

        receipt.append(String.format("Pedido : %s%n", order.id));

        receipt.append(String.format(
                "Data   : %s%n",
                order.createdAt.format(DATE_FORMAT)
        ));

        receipt.append(divider).append("\n");

        for (CartItem item : order.items) {
            receipt.append(formatItem(item)).append("\n");
        }

        receipt.append(divider).append("\n");

        receipt.append(formatValue("Subtotal", order.subtotal));

        if (order.paymentAdjustment.compareTo(BigDecimal.ZERO) != 0) {
            String label = order.paymentAdjustment.compareTo(BigDecimal.ZERO) < 0
                    ? "Desconto"
                    : "Acréscimo";

            receipt.append(formatValue(
                    label + " (" + order.paymentType + ")",
                    order.paymentAdjustment
            ));
        }

        receipt.append(formatValue(
                "Frete (" + order.shippingType + ")",
                order.shippingCost
        ));

        receipt.append(divider).append("\n");

        receipt.append(formatValue("TOTAL", order.total));

        receipt.append(separator);

        return receipt.toString();
    }

    /**
     * Formats and prints the receipt for the given order.
     *
     * @param order the order to print
     */
    public void print(Order order) {
        out.println(format(order));
    }

    private String formatItem(CartItem item) {
        return String.format(
                LOCALE,
                "%-22s %3d x %8s  %8s",
                item.product().name(),
                item.quantity(),
                formatMoney(item.product().price()),
                formatMoney(item.subtotal())
        );
    }

    private String formatValue(String label, BigDecimal value) {
        return String.format(
                "%-28s %18s%n",
                label,
                formatMoney(value)
        );
    }

    private String formatMoney(BigDecimal value) {
        return String.format(LOCALE, "R$ %,.2f", value);
    }

    private String center(String text) {
        int padding = (WIDTH - text.length()) / 2;

        return " " .repeat(Math.max(0, padding)) + text;
    }
}
