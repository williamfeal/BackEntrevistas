package com.example.orders.infrastructure.messaging.kafka.dto;

import com.example.orders.domain.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderEventPayload(
        UUID id,
        String customerId,
        OrderStatus status,
        Instant createdAt,
        Instant updatedAt,
        BigDecimal totalAmount,
        List<ItemPayload> items
) {

    public record ItemPayload(String productId, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}
}
