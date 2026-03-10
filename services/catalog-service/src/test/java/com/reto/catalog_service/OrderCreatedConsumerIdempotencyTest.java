package com.reto.catalog_service;

import com.reto.catalog_service.consumer.OrderCreatedConsumer;
import com.reto.catalog_service.domain.Product;
import com.reto.catalog_service.dto.OrderCreatedEvent;
import com.reto.catalog_service.repository.ProcessedEventRepository;
import com.reto.catalog_service.service.CatalogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class OrderCreatedConsumerIdempotencyTest {

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private OrderCreatedConsumer orderCreatedConsumer;

    @Autowired
    private ProcessedEventRepository processedEventRepository;

    private Product product;

    @BeforeEach
    void setUp() {
        processedEventRepository.deleteAll();
        product = catalogService.createProduct("Producto prueba", "SKU-TEST", 10000, 10);
    }

    @Test
    void shouldProcessEventOnlyOnce() {

        UUID eventId = UUID.randomUUID();

        OrderCreatedEvent.OrderCreatedItem item = new OrderCreatedEvent.OrderCreatedItem();
        item.setProductId(product.getId());
        item.setQuantity(2);

        OrderCreatedEvent event = new OrderCreatedEvent();
        event.setEventId(eventId);
        event.setCorrelationId("corr-test-1");
        event.setOrderId("order-test-1");
        event.setItems(List.of(item));
        event.setOccurredAt(Instant.now());

        MessageProperties props = new MessageProperties();
        props.setHeader("X-Correlation-Id", "corr-test-1");
        Message message = new Message(new byte[0], props);

        // Primer procesamiento
        orderCreatedConsumer.handleOrderCreated(event, message);

        Product updatedAfterFirst = catalogService.getProductById(product.getId());
        assertEquals(8, updatedAfterFirst.getStock());

        // Segundo procesamiento (mismo evento)
        orderCreatedConsumer.handleOrderCreated(event, message);

        Product updatedAfterSecond = catalogService.getProductById(product.getId());
        assertEquals(8, updatedAfterSecond.getStock());

        // Verificar que el evento quedó registrado en BD
        assertTrue(processedEventRepository.existsById(eventId.toString()));
    }
}