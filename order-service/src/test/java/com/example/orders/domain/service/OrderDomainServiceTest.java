package com.example.orders.domain.service;

import com.example.orders.domain.event.OrderCancelledEvent;
import com.example.orders.domain.event.OrderCreatedEvent;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderDomainServiceTest {

    private final OrderDomainService service = new OrderDomainService();

    @Test
    void createOrderShouldEmitEvent() {
        Order order = Order.create("customer-1", List.of(OrderItem.of("sku-1", 1, BigDecimal.TEN)));

        OrderCreatedEvent event = service.createOrder(order);

        assertThat(event).isNotNull();
        assertThat(event.order()).isEqualTo(order);
    }

    @Test
    void cancelOrderShouldChangeStatus() {
        Order order = Order.create("customer-1", List.of(OrderItem.of("sku-1", 1, BigDecimal.TEN)));

        OrderCancelledEvent event = service.cancelOrder(order);

        assertThat(event.order().getStatus()).isEqualTo(order.getStatus());
        assertThat(order.getStatus()).isEqualTo(com.example.orders.domain.model.OrderStatus.CANCELLED);
    }
}
