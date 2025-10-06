package com.example.orders.application.usecase;

import com.example.orders.application.dto.OrderResponse;

import java.util.List;

public interface ListOrdersUseCase {
    List<OrderResponse> list();
}
