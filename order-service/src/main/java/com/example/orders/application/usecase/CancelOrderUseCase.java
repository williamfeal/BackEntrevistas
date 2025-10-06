package com.example.orders.application.usecase;

import java.util.UUID;

public interface CancelOrderUseCase {
    void cancel(UUID orderId);
}
