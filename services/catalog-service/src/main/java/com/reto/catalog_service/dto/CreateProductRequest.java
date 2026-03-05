package com.reto.catalog_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateProductRequest(
    @NotBlank(message = "El nombre no puede estar vacío") 
    String name,
    
    String sku,
    
    @Min(value = 0, message = "El precio no puede ser negativo") 
    Integer price,
    
    @NotNull(message = "El stock es obligatorio") 
    @Min(value = 0, message = "El stock inicial no puede ser negativo") 
    Integer stock
) {}