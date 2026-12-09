package com.example.orders.infra.memory;

import com.example.orders.application.port.out.OrderRepository;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderId;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Another OUTBOUND adapter for the SAME port: stores orders in a Map.
 *
 * It serves two purposes:
 *  1. Show that you can swap persistence without touching domain or application
 *     (start with --orders.persistence=memory).
 *  2. Test the application services without Spring or a database.
 *
 * No annotations: it is registered in infra/config/PersistenceConfig.
 */
public class InMemoryOrderAdapter implements OrderRepository {

    private final Map<OrderId, Order> orders = new ConcurrentHashMap<>();

    @Override
    public Order save(Order order) {
        orders.put(order.id(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(OrderId id) {
        return Optional.ofNullable(orders.get(id));
    }
}
