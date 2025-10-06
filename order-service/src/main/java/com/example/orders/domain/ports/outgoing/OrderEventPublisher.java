package com.example.orders.domain.ports.outgoing;

import com.example.orders.domain.event.OrderCancelledEvent;
import com.example.orders.domain.event.OrderCreatedEvent;

public interface OrderEventPublisher {
    void publish(OrderCreatedEvent event);
    void publish(OrderCancelledEvent event);
}
