package com.example.orders.infrastructure.messaging.kafka;

import com.example.orders.domain.ports.incoming.PaymentEventHandler;
import com.example.orders.infrastructure.messaging.kafka.dto.PaymentEventPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaPaymentEventListener {

    private static final Logger log = LoggerFactory.getLogger(KafkaPaymentEventListener.class);

    private final PaymentEventHandler paymentEventHandler;

    public KafkaPaymentEventListener(PaymentEventHandler paymentEventHandler) {
        this.paymentEventHandler = paymentEventHandler;
    }

    @KafkaListener(topics = "${messaging.topics.payment-events}", groupId = "order-service")
    public void consume(PaymentEventPayload payload) {
        log.info("received payment event", java.util.Map.of(
                "orderId", payload.orderId(),
                "status", payload.status()));
        switch (payload.status()) {
            case "COMPLETED" -> paymentEventHandler.handlePaymentCompleted(payload.orderId());
            case "FAILED" -> paymentEventHandler.handlePaymentFailed(payload.orderId(), payload.reason());
            default -> log.warn("ignored payment event with status {}", payload.status());
        }
    }
}
