package com.example.orders.application.dto;

import com.example.orders.domain.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UpdateOrderCommand(
        @NotNull UUID orderId,
        @NotNull OrderStatus newStatus
) {
}
