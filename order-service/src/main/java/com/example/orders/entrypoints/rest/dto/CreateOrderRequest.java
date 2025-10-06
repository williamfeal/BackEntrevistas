package com.example.orders.entrypoints.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record CreateOrderRequest(
        @NotBlank String customerId,
        @NotEmpty List<@Valid Item> items
) {
    public record Item(
            @NotBlank String productId,
            @Positive int quantity,
            @NotNull BigDecimal unitPrice
    ) {}
}
