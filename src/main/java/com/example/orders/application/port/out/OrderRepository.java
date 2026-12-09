package com.example.orders.application.port.out;

import com.example.orders.domain.Order;
import com.example.orders.domain.OrderId;

import java.util.Optional;

/**
 * OUTBOUND port: what the application needs from the outside world to store orders.
 *
 * The application defines the contract in its own terms; infrastructure
 * implements it (JPA, in memory, a remote service...). This is the
 * "dependency inversion" that makes the hexagon work.
 */
public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(OrderId id);
}
