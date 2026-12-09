package com.example.orders.infra.rest;

import com.example.orders.application.port.in.CreateOrderUseCase;
import com.example.orders.domain.Order;
import com.example.orders.infra.rest.OrderDtos.CreateOrderRequest;
import com.example.orders.infra.rest.OrderDtos.LineResponse;
import com.example.orders.infra.rest.OrderDtos.OrderResponse;

/** Translates between the HTTP world (DTOs) and the application world (commands and domain). */
final class OrderRestMapper {

    private OrderRestMapper() {
    }

    static CreateOrderUseCase.Command toCommand(CreateOrderRequest request) {
        var lines = request.lines().stream()
                .map(l -> new CreateOrderUseCase.LineCommand(l.product(), l.quantity(), l.unitPrice()))
                .toList();
        return new CreateOrderUseCase.Command(request.customerId(), request.customerName(), request.currency(), lines);
    }

    static OrderResponse toResponse(Order order) {
        var lines = order.lines().stream()
                .map(l -> new LineResponse(l.product(), l.quantity(), l.unitPrice().amount(), l.subtotal().amount()))
                .toList();
        var total = order.total();
        return new OrderResponse(
                order.id().toString(),
                order.customer().id(),
                order.customer().name(),
                order.status().name(),
                lines,
                total.amount(),
                total.currency());
    }
}
