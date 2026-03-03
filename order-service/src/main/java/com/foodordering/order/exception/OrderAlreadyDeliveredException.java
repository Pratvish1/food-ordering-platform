package com.foodordering.order.exception;

public class OrderAlreadyDeliveredException extends RuntimeException {
    public OrderAlreadyDeliveredException(Long orderId) {
        super("Order with id " + orderId + " has already been delivered and cannot be modified");
    }
}
