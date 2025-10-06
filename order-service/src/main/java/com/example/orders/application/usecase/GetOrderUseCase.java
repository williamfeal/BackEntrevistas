package com.example.orders.application.usecase;

import com.example.orders.application.dto.OrderResponse;

import java.util.UUID;

public interface GetOrderUseCase {
    OrderResponse get(UUID orderId);
}
