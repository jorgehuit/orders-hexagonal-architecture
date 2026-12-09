package com.example.orders.application.service;

import com.example.orders.application.OrderNotFoundException;
import com.example.orders.application.port.in.CancelOrderUseCase;
import com.example.orders.application.port.out.OrderRepository;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderId;

public class CancelOrderService implements CancelOrderUseCase {

    private final OrderRepository repository;

    public CancelOrderService(OrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public Order cancel(OrderId id) {
        var order = repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
        return repository.save(order.cancel()); // the rule lives in Order.cancel()
    }
}
