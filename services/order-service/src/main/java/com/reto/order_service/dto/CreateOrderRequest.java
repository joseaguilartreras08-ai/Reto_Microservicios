package com.reto.order_service.dto;

import com.reto.order_service.model.OrderItem;
import java.math.BigDecimal;
import java.util.List;

public class CreateOrderRequest {
    private List<OrderItem> items;
    private BigDecimal total; // optional

    public CreateOrderRequest() {}

    public CreateOrderRequest(List<OrderItem> items, BigDecimal total) {
        this.items = items;
        this.total = total;
    }

    // Getters and setters
    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}