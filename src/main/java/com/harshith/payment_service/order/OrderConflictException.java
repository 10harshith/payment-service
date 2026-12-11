package com.harshith.payment_service.order;

public class OrderConflictException extends RuntimeException {
    public OrderConflictException(String merchantOrderRef) {
        super("Order " + merchantOrderRef + " already exists with different details");
    }
}