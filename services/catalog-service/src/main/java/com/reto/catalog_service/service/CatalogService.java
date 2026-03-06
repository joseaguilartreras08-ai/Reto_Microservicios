package com.reto.catalog_service.service;

import com.reto.catalog_service.domain.Product;
import com.reto.catalog_service.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CatalogService {

    private final ProductRepository productRepository;

    public CatalogService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product createProduct(String name, String sku, Integer price, Integer stock) {
        Product product = new Product();
        product.setId(UUID.randomUUID().toString());
        product.setName(name);
        product.setSku(sku);
        product.setPrice(price); 
        product.setStock(stock);
        product.setActive(true);
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + id));
    }

    public void deleteProduct(String id) {
        productRepository.deleteById(id);
    }

    public Product updateProduct(String id, String name, String sku, Integer price, Boolean active) {
        Product product = getProductById(id);
        if (name != null) product.setName(name);
        if (sku != null) product.setSku(sku);
        if (price != null) product.setPrice(price);
        if (active != null) product.setActive(active);
        return productRepository.save(product);
    }

    public synchronized Product addStock(String id, int quantity) {
        Product product = getProductById(id);
        product.setStock(product.getStock() + quantity);
        return productRepository.save(product);
    }

    public synchronized Product subtractStock(String id, int quantity) {
        Product product = getProductById(id);
        if (product.getStock() < quantity) {
            throw new RuntimeException("Stock insuficiente para el producto: " + id);
        }
        product.setStock(product.getStock() - quantity);
        return productRepository.save(product);
    }
}