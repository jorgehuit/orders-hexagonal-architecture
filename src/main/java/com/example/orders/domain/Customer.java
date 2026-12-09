package com.example.orders.domain;

/** The customer placing the order. For this example, an id and a name are enough. */
public record Customer(String id, String name) {

    public Customer {
        if (id == null || id.isBlank()) {
            throw new BusinessRuleException("Customer must have an id");
        }
        if (name == null || name.isBlank()) {
            throw new BusinessRuleException("Customer must have a name");
        }
    }
}
