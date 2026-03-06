package com.reto.catalog_service.controller;

import com.reto.catalog_service.dto.CreateProductRequest;
import com.reto.catalog_service.dto.StockRequest;
import com.reto.catalog_service.dto.UpdateProductRequest;
import com.reto.catalog_service.model.Product;
import com.reto.catalog_service.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final CatalogService catalogService;

    // Constructor único: solo necesitamos el servicio para mantener la arquitectura limpia
    public ProductController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product createProduct(@Valid @RequestBody CreateProductRequest request) {
        return catalogService.createProduct(
                request.name(), 
                request.sku(), 
                request.price() != null ? request.price().intValue() : null, // Fix HU7: Conversión segura
                request.stock()
        );
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return catalogService.getAllProducts();
    }

    @GetMapping("/{id}")
    public Product getProductById(@PathVariable String id) {
        return catalogService.getProductById(id);
    }

    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable String id, @Valid @RequestBody UpdateProductRequest request) {
        return catalogService.updateProduct(
                id, 
                request.name(), 
                request.sku(), 
                request.price() != null ? request.price().intValue() : null, // Fix HU7: Conversión segura
                request.active()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable String id) {
        catalogService.deleteProduct(id);
    }

    // --- Endpoints de Gestión de Stock (HU3/HU5) ---

    @PostMapping("/{id}/stock/add")
    public Product addStock(@PathVariable String id, @Valid @RequestBody StockRequest request) {
        return catalogService.addStock(id, request.quantity());
    }

    @PostMapping("/{id}/stock/subtract")
    public Product subtractStock(@PathVariable String id, @Valid @RequestBody StockRequest request) {
        return catalogService.subtractStock(id, request.quantity());
    }
}
