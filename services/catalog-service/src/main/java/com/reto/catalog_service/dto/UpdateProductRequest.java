package com.reto.catalog_service.dto;

import jakarta.validation.constraints.Min;

public record UpdateProductRequest(
    String name,
    String sku,
    @Min(value = 0, message = "El precio no puede ser negativo") 
    Integer price,
    Boolean active
) {}