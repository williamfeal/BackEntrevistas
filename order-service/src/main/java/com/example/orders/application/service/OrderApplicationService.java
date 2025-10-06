package com.example.orders.application.service;

import com.example.orders.application.dto.CreateOrderCommand;
import com.example.orders.application.dto.OrderResponse;
import com.example.orders.application.dto.UpdateOrderCommand;
import com.example.orders.application.usecase.CancelOrderUseCase;
import com.example.orders.application.usecase.CreateOrderUseCase;
import com.example.orders.application.usecase.GetOrderUseCase;
import com.example.orders.application.usecase.ListOrdersUseCase;
import com.example.orders.application.usecase.UpdateOrderStatusUseCase;
import com.example.orders.domain.event.OrderCancelledEvent;
import com.example.orders.domain.event.OrderCreatedEvent;
import com.example.orders.domain.exception.OrderNotFoundException;
import com.example.orders.domain.model.Order;
import com.example.orders.domain.model.OrderItem;
import com.example.orders.domain.model.OrderStatus;
import com.example.orders.domain.ports.incoming.PaymentEventHandler;
import com.example.orders.domain.ports.outgoing.OrderEventPublisher;
import com.example.orders.domain.ports.outgoing.OrderRepository;
import com.example.orders.domain.service.OrderDomainService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrderApplicationService implements
        CreateOrderUseCase,
        UpdateOrderStatusUseCase,
        CancelOrderUseCase,
        GetOrderUseCase,
        ListOrdersUseCase,
        PaymentEventHandler {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher eventPublisher;
    private final OrderDomainService orderDomainService;

    public OrderApplicationService(OrderRepository orderRepository,
                                   OrderEventPublisher eventPublisher,
                                   OrderDomainService orderDomainService) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
        this.orderDomainService = orderDomainService;
    }

    @Override
    @CachePut(value = "orders", key = "#result.id()")
    public OrderResponse create(CreateOrderCommand command) {
        Order order = Order.create(command.customerId(), command.items().stream()
                .map(item -> OrderItem.of(item.productId(), item.quantity(), item.unitPrice()))
                .toList());

        OrderCreatedEvent createdEvent = orderDomainService.createOrder(order);
        Order saved = orderRepository.save(order);
        eventPublisher.publish(createdEvent);
        return map(saved);
    }

    @Override
    @CachePut(value = "orders", key = "#command.orderId")
    public OrderResponse updateStatus(UpdateOrderCommand command) {
        Order order = orderRepository.findById(command.orderId())
                .orElseThrow(() -> new OrderNotFoundException("Order %s not found".formatted(command.orderId())));

        switch (command.newStatus()) {
            case PAID -> order.markAsPaid();
            case FULFILLED -> order.markAsFulfilled();
            case CANCELLED -> order.cancel();
            default -> throw new IllegalArgumentException("Unsupported status transition to " + command.newStatus());
        }

        Order updated = orderRepository.update(order);
        return map(updated);
    }

    @Override
    @CacheEvict(value = "orders", key = "#orderId")
    public void cancel(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order %s not found".formatted(orderId)));
        OrderCancelledEvent cancelledEvent = orderDomainService.cancelOrder(order);
        orderRepository.update(order);
        eventPublisher.publish(cancelledEvent);
    }

    @Override
    @Cacheable(value = "orders", key = "#orderId")
    public OrderResponse get(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order %s not found".formatted(orderId)));
        return map(order);
    }

    @Override
    public List<OrderResponse> list() {
        return orderRepository.findAll().stream()
                .map(this::map)
                .toList();
    }

    @Override
    public void handlePaymentCompleted(String orderId) {
        updateStatus(new UpdateOrderCommand(UUID.fromString(orderId), OrderStatus.PAID));
    }

    @Override
    public void handlePaymentFailed(String orderId, String reason) {
        cancel(UUID.fromString(orderId));
    }

    private OrderResponse map(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.totalAmount(),
                order.getItems().stream()
                        .map(item -> new OrderResponse.OrderLine(
                                item.getProductId(),
                                item.getQuantity(),
                                item.getUnitPrice(),
                                item.total()))
                        .toList()
        );
    }
}
