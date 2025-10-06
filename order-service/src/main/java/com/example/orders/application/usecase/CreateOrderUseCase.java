package com.example.orders.application.usecase;

import com.example.orders.application.dto.CreateOrderCommand;
import com.example.orders.application.dto.OrderResponse;

public interface CreateOrderUseCase {
    OrderResponse create(CreateOrderCommand command);
}
