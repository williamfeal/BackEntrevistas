package com.example.orders.domain.service;

import com.example.orders.domain.event.OrderCancelledEvent;
import com.example.orders.domain.event.OrderCreatedEvent;
import com.example.orders.domain.model.Order;

public class OrderDomainService {

    public OrderCreatedEvent createOrder(Order order) {
        return new OrderCreatedEvent(order);
    }

    public OrderCancelledEvent cancelOrder(Order order) {
        order.cancel();
        return new OrderCancelledEvent(order);
    }
}
