package com.reto.catalog_service;

import com.reto.catalog_service.exception.InsufficientStockException;
import com.reto.catalog_service.exception.ValidationException;
import com.reto.catalog_service.service.CatalogService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

//@Component
public class CatalogSmokeRunner implements CommandLineRunner {

    private final CatalogService catalogService;

    public CatalogSmokeRunner(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @Override
    public void run(String... args) {
        System.out.println("\n=== SMOKE TEST HU3 (Persona 1) ===");

        // 1) Crear producto OK
        var p = catalogService.createProduct("Teclado Gamer", "SKU-123", 120000, 10);
        System.out.println("CREATED -> id=" + p.getId() + " stock=" + p.getStock());

        // 2) Restar stock OK
        var p2 = catalogService.subtractStock(p.getId(), 3);
        System.out.println("SUBTRACT 3 -> stock=" + p2.getStock() + " (esperado 7)");

        // 3) Sumar stock OK
        var p3 = catalogService.addStock(p.getId(), 5);
        System.out.println("ADD 5 -> stock=" + p3.getStock() + " (esperado 12)");

        // 4) Intentar restar más de lo disponible -> debe lanzar InsufficientStockException
        try {
            catalogService.subtractStock(p.getId(), 999);
            System.out.println("ERROR: no debió permitir restar 999");
        } catch (InsufficientStockException ex) {
            System.out.println("OK InsufficientStockException -> " + ex.getMessage());
        }

        // 5) Validación: nombre vacío -> debe lanzar ValidationException
        try {
            catalogService.createProduct("   ", "SKU-X", 1000, 1);
            System.out.println("ERROR: no debió permitir nombre vacío");
        } catch (ValidationException ex) {
            System.out.println("OK ValidationException (name) -> " + ex.getMessage());
        }

        // 6) Validación: stock negativo -> debe lanzar ValidationException
        try {
            catalogService.createProduct("Mouse", "SKU-M", 50000, -1);
            System.out.println("ERROR: no debió permitir stock negativo");
        } catch (ValidationException ex) {
            System.out.println("OK ValidationException (stock) -> " + ex.getMessage());
        }

        System.out.println("=== FIN SMOKE TEST ===\n");
    }
}