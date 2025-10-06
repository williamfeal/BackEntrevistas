package com.example.orders.entrypoints.rest.controller;

import com.example.orders.application.dto.UpdateOrderCommand;
import com.example.orders.application.usecase.CancelOrderUseCase;
import com.example.orders.application.usecase.CreateOrderUseCase;
import com.example.orders.application.usecase.GetOrderUseCase;
import com.example.orders.application.usecase.ListOrdersUseCase;
import com.example.orders.application.usecase.UpdateOrderStatusUseCase;
import com.example.orders.domain.model.OrderStatus;
import com.example.orders.entrypoints.rest.dto.CreateOrderRequest;
import com.example.orders.entrypoints.rest.dto.OrderResource;
import com.example.orders.entrypoints.rest.dto.UpdateOrderStatusRequest;
import com.example.orders.entrypoints.rest.mapper.OrderRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@Validated
public class OrderRestController {

    private final CreateOrderUseCase createOrderUseCase;
    private final ListOrdersUseCase listOrdersUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final OrderRestMapper mapper;

    public OrderRestController(CreateOrderUseCase createOrderUseCase,
                               ListOrdersUseCase listOrdersUseCase,
                               GetOrderUseCase getOrderUseCase,
                               UpdateOrderStatusUseCase updateOrderStatusUseCase,
                               CancelOrderUseCase cancelOrderUseCase,
                               OrderRestMapper mapper) {
        this.createOrderUseCase = createOrderUseCase;
        this.listOrdersUseCase = listOrdersUseCase;
        this.getOrderUseCase = getOrderUseCase;
        this.updateOrderStatusUseCase = updateOrderStatusUseCase;
        this.cancelOrderUseCase = cancelOrderUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    public ResponseEntity<OrderResource> create(@Valid @RequestBody CreateOrderRequest request) {
        var response = createOrderUseCase.create(mapper.toCommand(request));
        return ResponseEntity.created(URI.create("/api/v1/orders/" + response.id()))
                .body(mapper.toResource(response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    public ResponseEntity<List<OrderResource>> list() {
        var responses = listOrdersUseCase.list().stream()
                .map(mapper::toResource)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    public ResponseEntity<OrderResource> get(@PathVariable UUID orderId) {
        var response = getOrderUseCase.get(orderId);
        return ResponseEntity.ok(mapper.toResource(response));
    }

    @PatchMapping("/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderResource> updateStatus(@PathVariable UUID orderId,
                                                      @Valid @RequestBody UpdateOrderStatusRequest request) {
        var response = updateOrderStatusUseCase.updateStatus(new UpdateOrderCommand(orderId, request.status()));
        return ResponseEntity.ok(mapper.toResource(response));
    }

    @DeleteMapping("/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cancel(@PathVariable UUID orderId) {
        cancelOrderUseCase.cancel(orderId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
