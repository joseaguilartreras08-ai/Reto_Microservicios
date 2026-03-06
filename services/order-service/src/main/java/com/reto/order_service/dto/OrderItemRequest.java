package com.reto.order_service.dto;

public record OrderItemRequest(
    String productId,
    Integer quantity
) {}
