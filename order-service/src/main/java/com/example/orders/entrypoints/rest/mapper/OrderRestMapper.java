package com.example.orders.entrypoints.rest.mapper;

import com.example.orders.application.dto.CreateOrderCommand;
import com.example.orders.application.dto.OrderResponse;
import com.example.orders.entrypoints.rest.dto.CreateOrderRequest;
import com.example.orders.entrypoints.rest.dto.OrderResource;
import org.springframework.stereotype.Component;

@Component
public class OrderRestMapper {

    public CreateOrderCommand toCommand(CreateOrderRequest request) {
        return new CreateOrderCommand(
                request.customerId(),
                request.items().stream()
                        .map(item -> new CreateOrderCommand.Item(item.productId(), item.quantity(), item.unitPrice()))
                        .toList()
        );
    }

    public OrderResource toResource(OrderResponse response) {
        return new OrderResource(
                response.id(),
                response.customerId(),
                response.status(),
                response.createdAt(),
                response.updatedAt(),
                response.totalAmount(),
                response.items().stream()
                        .map(item -> new OrderResource.OrderLineResource(
                                item.productId(),
                                item.quantity(),
                                item.unitPrice(),
                                item.lineTotal()))
                        .toList()
        );
    }
}
