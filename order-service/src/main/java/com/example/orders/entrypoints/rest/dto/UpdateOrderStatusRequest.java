package com.example.orders.entrypoints.rest.dto;

import com.example.orders.domain.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {
}
