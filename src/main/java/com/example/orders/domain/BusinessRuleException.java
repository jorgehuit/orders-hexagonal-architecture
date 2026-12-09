package com.example.orders.domain;

/**
 * Thrown when an operation violates a business rule.
 * It is a domain exception: it knows nothing about HTTP or status codes.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
