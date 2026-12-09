package com.example.orders.application.port.in;

import com.example.orders.domain.Order;

import java.math.BigDecimal;
import java.util.List;

/**
 * INBOUND port: what the outside world can ask the application to do.
 * The REST controller depends on this interface, not on its implementation.
 */
public interface CreateOrderUseCase {

    Order create(Command command);

    /** Input data for the use case, independent of the JSON format. */
    record Command(String customerId, String customerName, String currency, List<LineCommand> lines) {
    }

    record LineCommand(String product, int quantity, BigDecimal unitPrice) {
    }
}
