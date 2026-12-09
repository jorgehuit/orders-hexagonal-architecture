package com.example.orders.application;

import com.example.orders.application.port.in.CreateOrderUseCase.Command;
import com.example.orders.application.port.in.CreateOrderUseCase.LineCommand;
import com.example.orders.application.service.CancelOrderService;
import com.example.orders.application.service.CreateOrderService;
import com.example.orders.application.service.ShipOrderService;
import com.example.orders.domain.BusinessRuleException;
import com.example.orders.domain.OrderId;
import com.example.orders.domain.OrderStatus;
import com.example.orders.infra.memory.InMemoryOrderAdapter;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Use case tests WITHOUT Spring: we wire the services to the
 * in-memory adapter by hand. The ports are what make this possible.
 */
class OrderServicesTest {

    private final InMemoryOrderAdapter repository = new InMemoryOrderAdapter();
    private final CreateOrderService create = new CreateOrderService(repository);
    private final ShipOrderService ship = new ShipOrderService(repository);
    private final CancelOrderService cancel = new CancelOrderService(repository);

    private Command validCommand() {
        return new Command("c-1", "Ana", "USD",
                List.of(new LineCommand("Coffee", 2, new BigDecimal("45.50"))));
    }

    @Test
    void create_saves_the_order_in_the_repository() {
        var order = create.create(validCommand());

        assertThat(repository.findById(order.id())).contains(order);
    }

    @Test
    void cancelling_a_shipped_order_fails_and_leaves_the_stored_order_unchanged() {
        var order = create.create(validCommand());
        ship.ship(order.id());

        assertThatThrownBy(() -> cancel.cancel(order.id())).isInstanceOf(BusinessRuleException.class);
        assertThat(repository.findById(order.id())).get()
                .extracting(o -> o.status()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void cancelling_a_missing_order_throws_not_found() {
        assertThatThrownBy(() -> cancel.cancel(OrderId.newId()))
                .isInstanceOf(OrderNotFoundException.class);
    }
}
