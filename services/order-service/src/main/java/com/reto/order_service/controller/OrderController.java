package com.reto.order_service.controller;

import com.reto.order_service.client.StockClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;

import java.util.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final StockClient stockClient;

    public OrderController(StockClient stockClient){
        this.stockClient = stockClient;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Map request){

        Map response = stockClient.checkStock(request);

        Boolean available = (Boolean) response.get("available");

        if(!available){

            Map<String,Object> error = new HashMap<>();
            error.put("error","NO_STOCK");
            error.put("message","No hay stock suficiente");

            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        Map<String,String> success = new HashMap<>();
        success.put("status","ORDER_CREATED");

        return ResponseEntity.ok(success);
    }
}