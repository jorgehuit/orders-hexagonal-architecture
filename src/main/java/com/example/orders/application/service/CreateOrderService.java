package com.example.orders.application.service;

import com.example.orders.application.port.in.CreateOrderUseCase;
import com.example.orders.application.port.out.OrderRepository;
import com.example.orders.domain.Customer;
import com.example.orders.domain.Money;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderLine;

import java.util.List;

/**
 * Application service: it orchestrates, it does not decide.
 * It turns the command into domain objects, lets the domain apply
 * its rules and saves the result through the outbound port.
 *
 * Note: no @Service here. It is registered as a bean in infra/config.
 */
public class CreateOrderService implements CreateOrderUseCase {

    private final OrderRepository repository;

    public CreateOrderService(OrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public Order create(Command command) {
        var customer = new Customer(command.customerId(), command.customerName());
        List<OrderLine> lines = command.lines() == null ? List.of() : command.lines().stream()
                .map(l -> new OrderLine(l.product(), l.quantity(), new Money(l.unitPrice(), command.currency())))
                .toList();
        var order = Order.create(customer, lines);
        return repository.save(order);
    }
}
