package com.reto.catalog_service.dto;

public record CheckStockDetailResponse(
        String productId,
        int requested,
        int available,
        boolean ok,
        Integer price
) {}