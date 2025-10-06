package com.example.orders.application.dto;

import com.example.orders.domain.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String customerId,
        OrderStatus status,
        Instant createdAt,
        Instant updatedAt,
        BigDecimal totalAmount,
        List<OrderLine> items
) {
    public record OrderLine(String productId, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}
}
