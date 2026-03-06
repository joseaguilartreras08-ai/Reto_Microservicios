package com.reto.order_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(
        @NotBlank(message = "productId es obligatorio")
        String productId,

        @NotNull(message = "quantity es obligatoria")
        @Min(value = 1, message = "quantity debe ser mayor que 0")
        Integer quantity
) {}