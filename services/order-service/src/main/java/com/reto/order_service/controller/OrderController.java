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

    // Se inyectan ambos para unir la validación con la creación
    public OrderController(OrderService orderService, StockClient stockClient) {
        this.orderService = orderService;
        this.stockClient = stockClient;
    }

    /**
     * Crea una orden validando primero el stock disponible (HU5 + Main)
     */
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest request) {
        // 1. Llamada al servicio de Catálogo para verificar stock
        Map<String, Object> stockResponse = stockClient.checkStock(request);
        Boolean available = (Boolean) stockResponse.get("available");

        // 2. Si no hay stock, devolvemos 409 Conflict
        if (available == null || !available) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "NO_STOCK");
            error.put("message", "No hay stock suficiente para procesar el pedido");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        // 3. Si hay stock, procedemos a crear la orden en base de datos
        Order order = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable String id) {
        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    /**
     * Endpoint de salud estandarizado
     */
    @GetMapping("/ping")
    public ResponseEntity<Map<String, String>> ping() {
        return ResponseEntity.ok(Map.of(
            "service", "order-service",
            "status", "UP"
        ));
    }
}