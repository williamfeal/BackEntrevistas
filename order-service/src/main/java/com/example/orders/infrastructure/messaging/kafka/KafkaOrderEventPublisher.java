package com.example.orders.infrastructure.messaging.kafka;

import com.example.orders.domain.event.OrderCancelledEvent;
import com.example.orders.domain.event.OrderCreatedEvent;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderItem;
import com.example.orders.domain.ports.outgoing.OrderEventPublisher;
import com.example.orders.infrastructure.messaging.kafka.dto.OrderEventPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaOrderEventPublisher implements OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaOrderEventPublisher.class);

    private final KafkaTemplate<String, OrderEventPayload> kafkaTemplate;
    private final String orderCreatedTopic;
    private final String orderCancelledTopic;

    public KafkaOrderEventPublisher(KafkaTemplate<String, OrderEventPayload> kafkaTemplate,
                                    @Value("${messaging.topics.order-created}") String orderCreatedTopic,
                                    @Value("${messaging.topics.order-cancelled}") String orderCancelledTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.orderCreatedTopic = orderCreatedTopic;
        this.orderCancelledTopic = orderCancelledTopic;
    }

    @Override
    public void publish(OrderCreatedEvent event) {
        Order order = event.order();
        OrderEventPayload payload = map(order);
        kafkaTemplate.send(orderCreatedTopic, order.getId().toString(), payload);
        log.info("published order created event", java.util.Map.of("orderId", order.getId().toString()));
    }

    @Override
    public void publish(OrderCancelledEvent event) {
        Order order = event.order();
        OrderEventPayload payload = map(order);
        kafkaTemplate.send(orderCancelledTopic, order.getId().toString(), payload);
        log.info("published order cancelled event", java.util.Map.of("orderId", order.getId().toString()));
    }

    private OrderEventPayload map(Order order) {
        return new OrderEventPayload(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.totalAmount(),
                order.getItems().stream().map(this::map).toList()
        );
    }

    private OrderEventPayload.ItemPayload map(OrderItem item) {
        return new OrderEventPayload.ItemPayload(
                item.getProductId(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.total()
        );
    }
}
