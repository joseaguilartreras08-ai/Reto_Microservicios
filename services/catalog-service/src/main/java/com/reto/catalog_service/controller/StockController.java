package com.reto.catalog_service.controller;

import com.reto.catalog_service.domain.Product;
import com.reto.catalog_service.service.CatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stock")
public class StockController {

    private final CatalogService catalogService;

    public StockController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

   
    @PostMapping("/check")
    public ResponseEntity<Map<String, Boolean>> checkStock(@RequestBody Map<String, List<Map<String, Object>>> request) {
        List<Map<String, Object>> items = request.get("items");
        boolean allAvailable = true;

        if (items != null && !items.isEmpty()) {
            for (Map<String, Object> item : items) {
                String productId = (String) item.get("productId");
                
                int quantity = Integer.parseInt(item.get("quantity").toString());

                try {
                    Product product = catalogService.getProductById(productId);
                    
                    if (product.getStock() < quantity) {
                        allAvailable = false;
                        break;
                    }
                } catch (Exception e) {
                    
                    allAvailable = false;
                    break;
                }
            }
        } else {
            allAvailable = false; 
        }

       
        Map<String, Boolean> response = new HashMap<>();
        response.put("available", allAvailable);
        return ResponseEntity.ok(response);
    }
}