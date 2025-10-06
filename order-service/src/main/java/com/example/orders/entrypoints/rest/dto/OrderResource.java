package com.example.orders.entrypoints.rest.dto;

import com.example.orders.domain.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResource(
        UUID id,
        String customerId,
        OrderStatus status,
        Instant createdAt,
        Instant updatedAt,
        BigDecimal totalAmount,
        List<OrderLineResource> items
) {
    public record OrderLineResource(String productId, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}
}
