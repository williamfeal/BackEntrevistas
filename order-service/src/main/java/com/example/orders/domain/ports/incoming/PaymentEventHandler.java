package com.example.orders.domain.ports.incoming;

public interface PaymentEventHandler {
    void handlePaymentCompleted(String orderId);

    void handlePaymentFailed(String orderId, String reason);
}
