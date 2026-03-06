package com.reto.catalog_service.service;

import com.reto.catalog_service.domain.Product;
import com.reto.catalog_service.exception.InsufficientStockException;
import com.reto.catalog_service.exception.ProductNotFoundException;
import com.reto.catalog_service.exception.ValidationException;
import com.reto.catalog_service.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class CatalogService {

    private final ProductRepository productRepository;
    private final ConcurrentHashMap<String, ReentrantLock> productLocks = new ConcurrentHashMap<>();

    public CatalogService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    private ReentrantLock getLock(String productId) {
        return productLocks.computeIfAbsent(productId, id -> new ReentrantLock());
    }

    public Product createProduct(String name, String sku, Integer price, Integer stock) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("El nombre del producto no puede estar vacío");
        }
        if (stock == null || stock < 0) {
            throw new ValidationException("El stock no puede ser negativo");
        }

        Product product = new Product();
        product.setId(UUID.randomUUID().toString());
        product.setName(name.trim());
        product.setSku(sku);
        product.setPrice(price);
        product.setStock(stock);
        product.setActive(true);
        product.setCreatedAt(Instant.now());
        product.setUpdatedAt(Instant.now());

        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Producto no encontrado: " + id));
    }

    public void deleteProduct(String id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException("Producto no encontrado: " + id);
        }
        productRepository.deleteById(id);
    }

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

    public Product addStock(String id, int quantity) {
        if (quantity <= 0) {
            throw new ValidationException("La cantidad a agregar debe ser mayor que 0");
        }

        ReentrantLock lock = getLock(id);
        lock.lock();
        try {
            Product product = getProductById(id);
            product.setStock(product.getStock() + quantity);
            product.setUpdatedAt(Instant.now());
            return productRepository.save(product);
        } finally {
            lock.unlock();
        }
    }

    public Product subtractStock(String id, int quantity) {
        if (quantity <= 0) {
            throw new ValidationException("La cantidad a descontar debe ser mayor que 0");
        }

        ReentrantLock lock = getLock(id);
        lock.lock();
        try {
            Product product = getProductById(id);

            if (product.getStock() < quantity) {
                throw new InsufficientStockException(id, quantity, product.getStock());
            }

            product.setStock(product.getStock() - quantity);
            product.setUpdatedAt(Instant.now());
            return productRepository.save(product);
        } finally {
            lock.unlock();
        }
    }
}