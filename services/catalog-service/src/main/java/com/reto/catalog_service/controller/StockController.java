package com.reto.catalog_service.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/stock")
public class StockController {

    @PostMapping("/check")
    public Map<String, Object> checkStock(@RequestBody Map<String, Object> request) {

        // Simulación de stock en catálogo
        Map<String, Integer> stock = new HashMap<>();
        stock.put("p1", 10);
        stock.put("p2", 5);
        stock.put("p3", 0); // este producto NO tiene stock

        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> details = new ArrayList<>();

        boolean available = true;

        List<Map<String, Object>> items = (List<Map<String, Object>>) request.get("items");

        for (Map<String, Object> item : items) {

            String productId = (String) item.get("productId");
            int quantity = ((Number) item.get("quantity")).intValue();

            int availableStock = stock.getOrDefault(productId, 0);

            boolean ok = availableStock >= quantity;

            if (!ok) {
                available = false;
            }

            Map<String, Object> detail = new HashMap<>();
            detail.put("productId", productId);
            detail.put("requested", quantity);
            detail.put("available", availableStock);
            detail.put("ok", ok);

            details.add(detail);
        }

        response.put("available", available);
        response.put("details", details);

        return response;
    }
}