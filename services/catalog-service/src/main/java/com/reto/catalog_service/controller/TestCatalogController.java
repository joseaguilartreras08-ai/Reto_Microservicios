package com.reto.catalog_service.controller;

import com.reto.catalog_service.domain.Product;
import com.reto.catalog_service.service.CatalogService;
import org.springframework.web.bind.annotation.*;

//@RestController
@RequestMapping("/test")
public class TestCatalogController {

    private final CatalogService catalogService;

    public TestCatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    // Crear producto
    @PostMapping("/create")
    public Product create() {
        return catalogService.createProduct(
                "Teclado Gamer",
                "SKU-123",
                120000,
                10
        );
    }

    // Restar stock
    @PostMapping("/subtract/{id}")
    public Product subtract(@PathVariable String id) {
        return catalogService.subtractStock(id, 3);
    }

    // Sumar stock
    @PostMapping("/add/{id}")
    public Product add(@PathVariable String id) {
        return catalogService.addStock(id, 5);
    }
    // Excepcion por stock insuficiente
    @PostMapping("/subtractTooMuch/{id}")
    public Product subtractTooMuch(@PathVariable String id) {
        return catalogService.subtractStock(id, 999);
    }
}