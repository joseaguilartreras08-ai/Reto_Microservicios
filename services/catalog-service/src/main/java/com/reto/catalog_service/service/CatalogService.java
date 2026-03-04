package com.reto.catalog_service.service;

import com.reto.catalog_service.domain.Product;
import com.reto.catalog_service.exception.InsufficientStockException;
import com.reto.catalog_service.exception.ProductNotFoundException;
import com.reto.catalog_service.exception.ValidationException;
import com.reto.catalog_service.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class CatalogService {

    private final ProductRepository productRepository;

    // Lock por producto para evitar condiciones de carrera en stock
    private final ConcurrentHashMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    public CatalogService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    private ReentrantLock lockFor(String productId) {
        return locks.computeIfAbsent(productId, id -> new ReentrantLock());
    }

    // Persona 1: tú no tienes que hacer controller; pero sí la lógica
    public Product createProduct(String name, String sku, Integer price, int stock) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("name is required");
        }
        if (stock < 0) {
            throw new ValidationException("stock cannot be negative");
        }

        String id = UUID.randomUUID().toString();
        Product p = new Product(id, name.trim(), sku, price, stock, true);
        return productRepository.save(p);
    }

    public Product updateProduct(String id, String name, String sku, Integer price, Boolean active) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (name != null) {
            if (name.trim().isEmpty()) throw new ValidationException("name cannot be empty");
            p.setName(name.trim());
        }
        if (sku != null) p.setSku(sku);
        if (price != null) p.setPrice(price);
        if (active != null) p.setActive(active);

        p.touchUpdatedAt();
        return productRepository.save(p);
    }

    public Product addStock(String id, int qty) {
        if (qty <= 0) throw new ValidationException("qty must be > 0");

        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        ReentrantLock lock = lockFor(id);
        lock.lock();
        try {
            p.setStock(p.getStock() + qty);
            p.touchUpdatedAt();
            return productRepository.save(p);
        } finally {
            lock.unlock();
        }
    }

    public Product subtractStock(String id, int qty) {
        if (qty <= 0) throw new ValidationException("qty must be > 0");

        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        ReentrantLock lock = lockFor(id);
        lock.lock();
        try {
            int available = p.getStock();
            if (available < qty) {
                throw new InsufficientStockException(id, qty, available);
            }
            p.setStock(available - qty);
            p.touchUpdatedAt();
            return productRepository.save(p);
        } finally {
            lock.unlock();
        }
    }
}