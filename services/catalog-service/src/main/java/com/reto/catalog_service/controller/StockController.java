package com.reto.catalog_service.controller;

import com.reto.catalog_service.domain.Product;
import com.reto.catalog_service.dto.CheckStockDetailResponse;
import com.reto.catalog_service.dto.CheckStockItemRequest;
import com.reto.catalog_service.dto.CheckStockRequest;
import com.reto.catalog_service.dto.CheckStockResponse;
import com.reto.catalog_service.service.CatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/stock")
public class StockController {

    private final CatalogService catalogService;

    public StockController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @PostMapping("/check")
    public ResponseEntity<CheckStockResponse> checkStock(
            @RequestBody CheckStockRequest request,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        List<CheckStockDetailResponse> details = new ArrayList<>();
        boolean allAvailable = true;

        if (request == null || request.items() == null || request.items().isEmpty()) {
            return ResponseEntity.badRequest()
                    .header("X-Correlation-Id", correlationId)
                    .body(new CheckStockResponse(false, List.of()));
        }

        for (CheckStockItemRequest item : request.items()) {
            try {
                Product product = catalogService.getProductById(item.productId());

                int requested = item.quantity() == null ? 0 : item.quantity();
                int available = product.getStock();
                boolean ok = requested > 0 && available >= requested;

                details.add(new CheckStockDetailResponse(
                        item.productId(),
                        requested,
                        available,
                        ok,
                        product.getPrice()
                ));

                if (!ok) {
                    allAvailable = false;
                }

            } catch (Exception e) {
                details.add(new CheckStockDetailResponse(
                        item.productId(),
                        item.quantity() == null ? 0 : item.quantity(),
                        0,
                        false,
                        null
                ));
                allAvailable = false;
            }
        }

        return ResponseEntity.ok()
                .header("X-Correlation-Id", correlationId)
                .body(new CheckStockResponse(allAvailable, details));
    }
}