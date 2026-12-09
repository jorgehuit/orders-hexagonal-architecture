package com.example.orders.application;

import com.example.orders.domain.OrderId;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(OrderId id) {
        super("Order " + id + " does not exist");
    }
}
