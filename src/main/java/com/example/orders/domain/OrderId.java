package com.example.orders.domain;

import java.util.Objects;
import java.util.UUID;

/** Typed identifier: prevents mixing up an order id with any other UUID. */
public record OrderId(UUID value) {

    public OrderId {
        Objects.requireNonNull(value, "Order id is required");
    }

    public static OrderId newId() {
        return new OrderId(UUID.randomUUID());
    }

    public static OrderId of(String text) {
        return new OrderId(UUID.fromString(text));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
