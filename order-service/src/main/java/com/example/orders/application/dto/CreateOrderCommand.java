package com.example.orders.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record CreateOrderCommand(
        @NotBlank String customerId,
        @NotEmpty List<Item> items
) {
    public record Item(
            @NotBlank String productId,
            @Positive int quantity,
            @NotNull BigDecimal unitPrice
    ) {}
}
