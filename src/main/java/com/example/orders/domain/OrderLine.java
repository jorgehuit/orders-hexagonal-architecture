package com.example.orders.domain;

/** One line of the order: which product, how many units and at what unit price. */
public record OrderLine(String product, int quantity, Money unitPrice) {

    public OrderLine {
        if (product == null || product.isBlank()) {
            throw new BusinessRuleException("Order line must specify a product");
        }
        if (quantity <= 0) {
            throw new BusinessRuleException("Quantity must be greater than zero");
        }
        if (unitPrice == null) {
            throw new BusinessRuleException("Order line must have a price");
        }
    }

    public Money subtotal() {
        return unitPrice.multiply(quantity);
    }
}
