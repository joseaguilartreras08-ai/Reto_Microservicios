package com.reto.order_service.controller;

import com.reto.order_service.client.StockClient;
import com.reto.order_service.dto.CreateOrderRequest;
import com.reto.order_service.dto.OrderCreatedEvent;
import com.reto.order_service.messaging.OrderEventPublisher;
import com.reto.order_service.model.Order;
import com.reto.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final StockClient stockClient;
    private final OrderEventPublisher orderEventPublisher;

    public OrderController(
            OrderService orderService,
            StockClient stockClient,
            OrderEventPublisher orderEventPublisher
    ) {
        this.orderService = orderService;
        this.stockClient = stockClient;
        this.orderEventPublisher = orderEventPublisher;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        Map<String, Object> stockCheckRequest = new HashMap<>();
        stockCheckRequest.put("items", request.items());

        Map<String, Object> stockResponse = stockClient.checkStock(stockCheckRequest, correlationId);
        Boolean available = (Boolean) stockResponse.get("available");

        if (available == null || !available) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "NO_STOCK");
            error.put("message", "No hay stock suficiente");
            error.put("correlationId", correlationId);

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .header("X-Correlation-Id", correlationId)
                    .body(error);
        }

        Map<String, Integer> pricesByProductId = new HashMap<>();
        List<Map<String, Object>> details = (List<Map<String, Object>>) stockResponse.get("details");

        if (details != null) {
            for (Map<String, Object> detail : details) {
                String productId = (String) detail.get("productId");
                Object priceObj = detail.get("price");

                if (productId != null && priceObj != null) {
                    Integer price;
                    if (priceObj instanceof Integer) {
                        price = (Integer) priceObj;
                    } else {
                        price = Integer.valueOf(priceObj.toString());
                    }
                    pricesByProductId.put(productId, price);
                }
            }
        }

        Order order = orderService.createOrder(request, pricesByProductId);

        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setEventId(UUID.randomUUID());
        event.setCorrelationId(correlationId);
        event.setOrderId(order.getId());
        event.setItems(request.items());
        event.setOccurredAt(Instant.now());

        orderEventPublisher.publishOrderCreated(event);

        return ResponseEntity.status(HttpStatus.CREATED)
                .header("X-Correlation-Id", correlationId)
                .body(order);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(
            @PathVariable String id,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        Order order = orderService.getOrderById(id);

        return ResponseEntity.ok()
                .header("X-Correlation-Id", correlationId)
                .body(order);
    }

    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> ping(
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "order ok");

        return ResponseEntity.ok()
                .header("X-Correlation-Id", correlationId)
                .body(response);
    }
}