package com.reto.order_service.controller;

import com.reto.order_service.client.StockClient;
import com.reto.order_service.dto.CreateOrderRequest;
import com.reto.order_service.model.Order;
import com.reto.order_service.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final StockClient stockClient;

    
    public OrderController(OrderService orderService, StockClient stockClient) {
        this.orderService = orderService;
        this.stockClient = stockClient;
    }

   
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest request) {
        
        Map<String, Object> stockCheckRequest = new HashMap<>();
        stockCheckRequest.put("items", request.items()); 
        Map<String, Object> stockResponse = stockClient.checkStock(stockCheckRequest);
        Boolean available = (Boolean) stockResponse.get("available");

        if (available == null || !available) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "NO_STOCK");
            error.put("message", "No hay stock suficiente");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        
        Order order = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable String id) {
        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

   
    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> ping() {
        return ResponseEntity.ok(Map.of(
            "service", "order-service",
            "status", "UP"
        ));
    }
}