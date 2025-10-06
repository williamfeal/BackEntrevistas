package com.example.orders.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Order {

    private final UUID id;
    private final String customerId;
    private final List<OrderItem> items;
    private final Instant createdAt;
    private OrderStatus status;
    private Instant updatedAt;

    private Order(UUID id, String customerId, List<OrderItem> items, Instant createdAt, OrderStatus status, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.customerId = Objects.requireNonNull(customerId, "customerId must not be null");
        if (customerId.isBlank()) {
            throw new IllegalArgumentException("customerId must not be blank");
        }
        this.items = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(items, "items must not be null")));
        if (this.items.isEmpty()) {
            throw new IllegalArgumentException("items must not be empty");
        }
        this.createdAt = Objects.requireNonNullElse(createdAt, Instant.now());
        this.status = Objects.requireNonNullElse(status, OrderStatus.CREATED);
        this.updatedAt = Objects.requireNonNullElse(updatedAt, this.createdAt);
    }

    public static Order create(String customerId, List<OrderItem> items) {
        return new Order(UUID.randomUUID(), customerId, items, Instant.now(), OrderStatus.CREATED, Instant.now());
    }

    public static Order restore(UUID id, String customerId, List<OrderItem> items, Instant createdAt, OrderStatus status, Instant updatedAt) {
        return new Order(id, customerId, items, createdAt, status, updatedAt);
    }

    public UUID getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public BigDecimal totalAmount() {
        return items.stream()
                .map(OrderItem::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void markAsPaid() {
        transitionTo(OrderStatus.PAID);
    }

    public void markAsFulfilled() {
        transitionTo(OrderStatus.FULFILLED);
    }

    public void cancel() {
        transitionTo(OrderStatus.CANCELLED);
    }

    private void transitionTo(OrderStatus newStatus) {
        if (this.status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cancelled orders cannot change status");
        }
        if (this.status == newStatus) {
            return;
        }
        this.status = newStatus;
        this.updatedAt = Instant.now();
    }
}
