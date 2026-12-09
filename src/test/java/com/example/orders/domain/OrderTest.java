package com.example.orders.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Domain tests: plain JUnit, no Spring, no database.
 * They run in milliseconds.
 */
class OrderTest {

    private final Customer ana = new Customer("c-1", "Ana");
    private final OrderLine twoCoffees = new OrderLine("Coffee", 2, Money.of("45.50", "USD"));
    private final OrderLine oneBread = new OrderLine("Bread", 1, Money.of("20", "USD"));

    @Test
    void a_new_order_starts_CREATED_and_computes_its_total() {
        var order = Order.create(ana, List.of(twoCoffees, oneBread));

        assertThat(order.status()).isEqualTo(OrderStatus.CREATED);
        assertThat(order.total()).isEqualTo(Money.of("111.00", "USD"));
    }

    @Test
    void an_empty_order_cannot_be_created() {
        assertThatThrownBy(() -> Order.create(ana, List.of()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("at least one line");
    }

    @Test
    void currencies_cannot_be_mixed() {
        var inEuros = new OrderLine("Tea", 1, Money.of("3", "EUR"));

        assertThatThrownBy(() -> Order.create(ana, List.of(twoCoffees, inEuros)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void a_CREATED_order_can_be_cancelled() {
        var cancelled = Order.create(ana, List.of(twoCoffees)).cancel();

        assertThat(cancelled.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void a_SHIPPED_order_cannot_be_cancelled() {
        var shipped = Order.create(ana, List.of(twoCoffees)).ship();

        assertThatThrownBy(shipped::cancel)
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("A SHIPPED order cannot be cancelled");
    }

    @Test
    void a_CANCELLED_order_cannot_be_shipped() {
        var cancelled = Order.create(ana, List.of(twoCoffees)).cancel();

        assertThatThrownBy(cancelled::ship).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void changing_status_does_not_modify_the_original_order() {
        var original = Order.create(ana, List.of(twoCoffees));
        original.ship();

        assertThat(original.status()).isEqualTo(OrderStatus.CREATED);
    }
}
