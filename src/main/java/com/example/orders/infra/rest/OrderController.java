package com.example.orders.infra.rest;

import com.example.orders.application.port.in.CancelOrderUseCase;
import com.example.orders.application.port.in.CreateOrderUseCase;
import com.example.orders.application.port.in.GetOrderUseCase;
import com.example.orders.application.port.in.ShipOrderUseCase;
import com.example.orders.domain.OrderId;
import com.example.orders.infra.rest.OrderDtos.CreateOrderRequest;
import com.example.orders.infra.rest.OrderDtos.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * INBOUND (or "driving") adapter: turns HTTP requests into calls
 * to the inbound ports. It contains no business rules.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final CreateOrderUseCase createOrder;
    private final GetOrderUseCase getOrder;
    private final ShipOrderUseCase shipOrder;
    private final CancelOrderUseCase cancelOrder;

    public OrderController(CreateOrderUseCase createOrder,
                           GetOrderUseCase getOrder,
                           ShipOrderUseCase shipOrder,
                           CancelOrderUseCase cancelOrder) {
        this.createOrder = createOrder;
        this.getOrder = getOrder;
        this.shipOrder = shipOrder;
        this.cancelOrder = cancelOrder;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        var order = createOrder.create(OrderRestMapper.toCommand(request));
        return ResponseEntity
                .created(URI.create("/orders/" + order.id()))
                .body(OrderRestMapper.toResponse(order));
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable String id) {
        return OrderRestMapper.toResponse(getOrder.get(OrderId.of(id)));
    }

    @PostMapping("/{id}/ship")
    public OrderResponse ship(@PathVariable String id) {
        return OrderRestMapper.toResponse(shipOrder.ship(OrderId.of(id)));
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable String id) {
        return OrderRestMapper.toResponse(cancelOrder.cancel(OrderId.of(id)));
    }
}
