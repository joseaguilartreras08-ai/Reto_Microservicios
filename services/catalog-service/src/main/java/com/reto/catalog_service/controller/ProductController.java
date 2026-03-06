package com.reto.catalog_service.controller;

import com.reto.catalog_service.domain.Product;
import com.reto.catalog_service.dto.CreateProductRequest;
import com.reto.catalog_service.dto.StockRequest;
import com.reto.catalog_service.dto.UpdateProductRequest;
import com.reto.catalog_service.exception.ProductNotFoundException;
import com.reto.catalog_service.repository.ProductRepository;
import com.reto.catalog_service.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final CatalogService catalogService;
    private final ProductRepository productRepository;

    public ProductController(CatalogService catalogService, ProductRepository productRepository) {
        this.catalogService = catalogService;
        this.productRepository = productRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product createProduct(@Valid @RequestBody CreateProductRequest request) {
        return catalogService.createProduct(
                request.name(), request.sku(), request.price() != null ? request.price().intValue() : null,
                request.stock());
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @GetMapping("/{id}")
    public Product getProductById(@PathVariable String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable String id, @Valid @RequestBody UpdateProductRequest request) {
        return catalogService.updateProduct(
                id, request.name(), request.sku(), request.price() != null ? request.price().intValue() : null, request.active());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable String id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }

    // --- ENDPOINTS DE STOCK ---

    @PostMapping("/{id}/stock/add")
    public Product addStock(@PathVariable String id, @Valid @RequestBody StockRequest request) {
        return catalogService.addStock(id, request.quantity());
    }

    @PostMapping("/{id}/stock/subtract")
    public Product subtractStock(@PathVariable String id, @Valid @RequestBody StockRequest request) {
        return catalogService.subtractStock(id, request.quantity());
    }
}