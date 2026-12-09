package com.example.orders.application.port.in;

import com.example.orders.domain.Order;
import com.example.orders.domain.OrderId;

/** Read-only inbound port. */
public interface GetOrderUseCase {

    Order get(OrderId id);
}
