package com.example.orders.infrastructure.messaging.kafka.dto;

public record PaymentEventPayload(String paymentId, String orderId, String status, String reason) {
}
