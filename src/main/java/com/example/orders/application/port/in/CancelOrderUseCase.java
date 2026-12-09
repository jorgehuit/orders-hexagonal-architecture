package com.example.orders.application.port.in;

import com.example.orders.domain.Order;
import com.example.orders.domain.OrderId;

/** Inbound port to cancel an order. */
public interface CancelOrderUseCase {

    Order cancel(OrderId id);
}
