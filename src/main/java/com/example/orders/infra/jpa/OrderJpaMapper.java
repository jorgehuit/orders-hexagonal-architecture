package com.example.orders.infra.jpa;

import com.example.orders.domain.Customer;
import com.example.orders.domain.Money;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderId;
import com.example.orders.domain.OrderLine;
import com.example.orders.domain.OrderStatus;

/** Translates between the domain and the JPA entities. */
final class OrderJpaMapper {

    private OrderJpaMapper() {
    }

    static OrderEntity toEntity(Order order) {
        var lines = order.lines().stream()
                .map(l -> new OrderLineEntity(l.product(), l.quantity(), l.unitPrice().amount()))
                .toList();
        return new OrderEntity(
                order.id().value(),
                order.customer().id(),
                order.customer().name(),
                order.status().name(),
                order.total().currency(),
                lines);
    }

    static Order toDomain(OrderEntity entity) {
        var lines = entity.getLines().stream()
                .map(l -> new OrderLine(l.getProduct(), l.getQuantity(), new Money(l.getUnitPrice(), entity.getCurrency())))
                .toList();
        return new Order(
                new OrderId(entity.getId()),
                new Customer(entity.getCustomerId(), entity.getCustomerName()),
                lines,
                OrderStatus.valueOf(entity.getStatus()));
    }
}
