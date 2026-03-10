package com.reto.catalog_service.service;

import com.reto.catalog_service.domain.Product;
import com.reto.catalog_service.exception.InsufficientStockException;
import com.reto.catalog_service.exception.ProductNotFoundException;
import com.reto.catalog_service.exception.ValidationException;
import com.reto.catalog_service.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class CatalogService {

    private final ProductRepository productRepository;

    public CatalogService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public Product createProduct(String name, String sku, Integer price, Integer stock) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("El nombre del producto no puede estar vacío");
        }
        if (stock == null || stock < 0) {
            throw new ValidationException("El stock no puede ser negativo");
        }

        Product product = new Product();
        product.setName(name.trim());
        product.setSku(sku);
        product.setPrice(price);
        product.setStock(stock);
        product.setActive(true);
        product.setCreatedAt(Instant.now());
        product.setUpdatedAt(Instant.now());

        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product getProductById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Producto no encontrado: " + id));
    }

    @Transactional
    public void deleteProduct(String id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException("Producto no encontrado: " + id);
        }
        productRepository.deleteById(id);
    }

    @Transactional
    public Product updateProduct(String id, String name, String sku, Integer price, Boolean active) {
        Product product = getProductById(id);

        if (name != null) {
            if (name.isBlank()) {
                throw new ValidationException("El nombre del producto no puede estar vacío");
            }
            product.setName(name.trim());
        }

        if (sku != null) {
            product.setSku(sku);
        }
        if (price != null) {
            product.setPrice(price);
        }
        if (active != null) {
            product.setActive(active);
        }

        product.setUpdatedAt(Instant.now());
        return productRepository.save(product);
    }

    @Transactional
    public Product addStock(String id, int quantity) {
        if (quantity <= 0) {
            throw new ValidationException("La cantidad a agregar debe ser mayor que 0");
        }

        Product product = productRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ProductNotFoundException("Producto no encontrado: " + id));

        product.setStock(product.getStock() + quantity);
        product.setUpdatedAt(Instant.now());

        return productRepository.save(product);
    }

    @Transactional
    public Product subtractStock(String id, int quantity) {
        if (quantity <= 0) {
            throw new ValidationException("La cantidad a descontar debe ser mayor que 0");
        }

        Product product = productRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ProductNotFoundException("Producto no encontrado: " + id));

        if (product.getStock() < quantity) {
            throw new InsufficientStockException(id, quantity, product.getStock());
        }

        product.setStock(product.getStock() - quantity);
        product.setUpdatedAt(Instant.now());

        return productRepository.save(product);
    }
}