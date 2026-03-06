package com.reto.catalog_service.dto;

public record CheckStockItemRequest(
        String productId,
        Integer quantity
) {}