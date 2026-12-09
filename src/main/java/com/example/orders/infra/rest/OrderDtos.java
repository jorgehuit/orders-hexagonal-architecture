package com.example.orders.infra.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTOs: the shape of the JSON going in and out over HTTP.
 * They are kept apart from the domain on purpose: if the API contract
 * changes, the domain does not notice, and vice versa.
 */
public final class OrderDtos {

    private OrderDtos() {
    }

    public record CreateOrderRequest(
            @NotBlank String customerId,
            @NotBlank String customerName,
            @NotBlank String currency,
            @NotEmpty List<@Valid LineRequest> lines) {
    }

    public record LineRequest(@NotBlank String product, int quantity, @NotNull BigDecimal unitPrice) {
    }

    public record OrderResponse(
            String id,
            String customerId,
            String customerName,
            String status,
            List<LineResponse> lines,
            BigDecimal total,
            String currency) {
    }

    public record LineResponse(String product, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {
    }
}
