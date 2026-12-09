package com.example.orders.application.service;

import com.example.orders.application.OrderNotFoundException;
import com.example.orders.application.port.in.GetOrderUseCase;
import com.example.orders.application.port.out.OrderRepository;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderId;

public class GetOrderService implements GetOrderUseCase {

    private final OrderRepository repository;

    public GetOrderService(OrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public Order get(OrderId id) {
        return repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}
