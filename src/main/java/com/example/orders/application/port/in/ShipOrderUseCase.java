package com.example.orders.application.port.in;

import com.example.orders.domain.Order;
import com.example.orders.domain.OrderId;

/** Inbound port to mark an order as shipped. */
public interface ShipOrderUseCase {

    Order ship(OrderId id);
}
