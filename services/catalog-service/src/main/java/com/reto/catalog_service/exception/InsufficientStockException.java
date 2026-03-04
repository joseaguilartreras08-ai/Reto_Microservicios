package com.reto.catalog_service.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String id, int requested, int available) {
        super("Insufficient stock for product " + id + ". Requested=" + requested + ", Available=" + available);
    }
}