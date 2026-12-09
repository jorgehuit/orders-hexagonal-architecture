package com.example.orders.domain;

import java.util.List;
import java.util.Objects;

/**
 * Root of the Order aggregate.
 *
 * Business rules live here, in plain Java: no Spring, JPA or Jackson
 * annotations. That is why it can be tested with a simple {@code new}.
 *
 * It is immutable: every state change returns a new Order.
 */
public record Order(OrderId id, Customer customer, List<OrderLine> lines, OrderStatus status) {

    public Order {
        Objects.requireNonNull(id, "Order must have an id");
        Objects.requireNonNull(customer, "Order must have a customer");
        Objects.requireNonNull(status, "Order must have a status");
        if (lines == null || lines.isEmpty()) {
            throw new BusinessRuleException("An order must have at least one line");
        }
        lines = List.copyOf(lines);
        String currency = lines.getFirst().unitPrice().currency();
        if (lines.stream().anyMatch(l -> !l.unitPrice().currency().equals(currency))) {
            throw new BusinessRuleException("All order lines must use the same currency");
        }
    }

    /** Factory for new orders: they are always born in CREATED status. */
    public static Order create(Customer customer, List<OrderLine> lines) {
        return new Order(OrderId.newId(), customer, lines, OrderStatus.CREATED);
    }

    public Money total() {
        Money zero = Money.zero(lines.getFirst().unitPrice().currency());
        return lines.stream().map(OrderLine::subtotal).reduce(zero, Money::add);
    }

    public Order ship() {
        if (status != OrderStatus.CREATED) {
            throw new BusinessRuleException("Only a CREATED order can be shipped (current status: " + status + ")");
        }
        return withStatus(OrderStatus.SHIPPED);
    }

    public Order cancel() {
        if (status == OrderStatus.SHIPPED) {
            throw new BusinessRuleException("A SHIPPED order cannot be cancelled");
        }
        if (status == OrderStatus.CANCELLED) {
            throw new BusinessRuleException("The order is already cancelled");
        }
        return withStatus(OrderStatus.CANCELLED);
    }

    private Order withStatus(OrderStatus newStatus) {
        return new Order(id, customer, lines, newStatus);
    }
}
