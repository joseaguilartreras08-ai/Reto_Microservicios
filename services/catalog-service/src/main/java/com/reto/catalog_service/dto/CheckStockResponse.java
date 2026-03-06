package com.reto.catalog_service.dto;

import java.util.List;

public record CheckStockResponse(
        boolean available,
        List<CheckStockDetailResponse> details
) {}