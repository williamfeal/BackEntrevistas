package com.example.orders.application.service;

import com.example.orders.application.dto.CreateOrderCommand;
import com.example.orders.domain.event.OrderCreatedEvent;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderItem;
import com.example.orders.domain.ports.outgoing.OrderEventPublisher;
import com.example.orders.domain.ports.outgoing.OrderRepository;
import com.example.orders.domain.service.OrderDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class OrderApplicationServiceTest {

    private OrderRepository orderRepository;
    private OrderEventPublisher eventPublisher;
    private OrderApplicationService service;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        eventPublisher = mock(OrderEventPublisher.class);
        service = new OrderApplicationService(orderRepository, eventPublisher, new OrderDomainService());
    }

    @Test
    void createShouldPersistAndPublishEvent() {
        CreateOrderCommand command = new CreateOrderCommand("customer-1", List.of(new CreateOrderCommand.Item("sku-1", 1, BigDecimal.TEN)));
        ArgumentCaptor<OrderCreatedEvent> eventCaptor = ArgumentCaptor.forClass(OrderCreatedEvent.class);

        when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0, Order.class));

        var response = service.create(command);

        verify(orderRepository).save(any(Order.class));
        verify(eventPublisher).publish(eventCaptor.capture());

        assertThat(response.customerId()).isEqualTo("customer-1");
        assertThat(eventCaptor.getValue().order().getCustomerId()).isEqualTo("customer-1");
    }

    @Test
    void updateStatusShouldPersistChanges() {
        Order order = Order.create("customer-1", List.of(OrderItem.of("sku-1", 1, BigDecimal.TEN)));
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.update(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.updateStatus(new com.example.orders.application.dto.UpdateOrderCommand(order.getId(), com.example.orders.domain.model.OrderStatus.PAID));

        verify(orderRepository).update(order);
        assertThat(response.status()).isEqualTo(com.example.orders.domain.model.OrderStatus.PAID);
    }
}
