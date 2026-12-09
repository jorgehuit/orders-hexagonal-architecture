package com.example.orders.application.service;

import com.example.orders.application.OrderNotFoundException;
import com.example.orders.application.port.in.ShipOrderUseCase;
import com.example.orders.application.port.out.OrderRepository;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderId;

public class ShipOrderService implements ShipOrderUseCase {

    private final OrderRepository repository;

    public ShipOrderService(OrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public Order ship(OrderId id) {
        var order = repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        return repository.save(order.ship());
    }
}
