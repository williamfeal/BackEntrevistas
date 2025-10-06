package com.example.orders.domain.event;

import com.example.orders.domain.model.Order;

public record OrderCancelledEvent(Order order) {
}
