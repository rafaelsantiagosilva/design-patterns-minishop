package com.minishop.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Order {
    public String id;
    public LocalDateTime createdAt;
    public List<CartItem> items;
    public PaymentType paymentType;
    public int installments;
    public ShippingType shippingType;
    public BigDecimal subtotal;
    public BigDecimal paymentAdjustment;
    public BigDecimal shippingCost;
    public BigDecimal total;

    public Order(
            String id,
            LocalDateTime createdAt,
            List<CartItem> items,
            PaymentType paymentType,
            int installments,
            ShippingType shippingType,
            BigDecimal subtotal,
            BigDecimal paymentAdjustment,
            BigDecimal shippingCost,
            BigDecimal total
    ) {
        this.id = id;
        this.createdAt = createdAt;
        this.items = items;
        this.paymentType = paymentType;
        this.installments = installments;
        this.shippingType = shippingType;
        this.subtotal = subtotal;
        this.paymentAdjustment = paymentAdjustment;
        this.shippingCost = shippingCost;
        this.total = total;
    }
}
