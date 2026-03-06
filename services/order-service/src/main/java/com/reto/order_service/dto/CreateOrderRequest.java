package com.reto.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateOrderRequest(
        @NotEmpty(message = "La orden debe tener al menos un item")
        List<@Valid OrderItemRequest> items
) {}