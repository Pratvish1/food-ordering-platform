package com.foodordering.order.exception;

public class RestaurantServiceException extends RuntimeException {
    public RestaurantServiceException(String message) {
        super(message);
    }
}
