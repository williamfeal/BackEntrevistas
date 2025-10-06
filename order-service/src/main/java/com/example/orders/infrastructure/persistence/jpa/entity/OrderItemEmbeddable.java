package com.example.orders.infrastructure.persistence.jpa.entity;

import com.example.orders.domain.model.OrderItem;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class OrderItemEmbeddable {

    private String productId;
    private int quantity;
    private BigDecimal unitPrice;

    public static OrderItemEmbeddable fromDomain(OrderItem item) {
        OrderItemEmbeddable embeddable = new OrderItemEmbeddable();
        embeddable.productId = item.getProductId();
        embeddable.quantity = item.getQuantity();
        embeddable.unitPrice = item.getUnitPrice();
        return embeddable;
    }

    public OrderItem toDomain() {
        return OrderItem.of(productId, quantity, unitPrice);
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}
