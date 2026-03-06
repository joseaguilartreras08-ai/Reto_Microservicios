package com.reto.catalog_service.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class OrderCreatedEvent {

    private UUID eventId;
    private String correlationId;
    private String orderId;
    private List<OrderCreatedItem> items;
    private Instant occurredAt;

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public List<OrderCreatedItem> getItems() {
        return items;
    }

    public void setItems(List<OrderCreatedItem> items) {
        this.items = items;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }

    public static class OrderCreatedItem {
        private String productId;
        private Integer quantity;

        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}