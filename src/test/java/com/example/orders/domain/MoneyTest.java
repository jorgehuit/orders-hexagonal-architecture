package com.example.orders.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void adds_and_multiplies_with_two_decimals() {
        var price = Money.of("10.005", "USD");

        assertThat(price.amount()).isEqualByComparingTo("10.01");
        assertThat(price.multiply(3)).isEqualTo(Money.of("30.03", "USD"));
        assertThat(price.add(Money.of("1", "USD"))).isEqualTo(Money.of("11.01", "USD"));
    }

    @Test
    void rejects_negative_amounts() {
        assertThatThrownBy(() -> Money.of("-1", "USD")).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void does_not_add_different_currencies() {
        assertThatThrownBy(() -> Money.of("1", "USD").add(Money.of("1", "EUR")))
                .isInstanceOf(BusinessRuleException.class);
    }
}
