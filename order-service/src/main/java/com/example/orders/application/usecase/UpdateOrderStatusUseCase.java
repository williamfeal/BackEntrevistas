package com.example.orders.application.usecase;

import com.example.orders.application.dto.OrderResponse;
import com.example.orders.application.dto.UpdateOrderCommand;

public interface UpdateOrderStatusUseCase {
    OrderResponse updateStatus(UpdateOrderCommand command);
}
