package com.reto.catalog_service.consumer;

import com.reto.catalog_service.dto.OrderCreatedEvent;
import com.reto.catalog_service.service.CatalogService;
import com.reto.catalog_service.service.IdempotencyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class OrderCreatedConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedConsumer.class);

    private final CatalogService catalogService;
    private final IdempotencyService idempotencyService;

    public OrderCreatedConsumer(CatalogService catalogService, IdempotencyService idempotencyService) {
        this.catalogService = catalogService;
        this.idempotencyService = idempotencyService;
    }

    @RabbitListener(queues = "catalog.order.created")
    public void handleOrderCreated(OrderCreatedEvent event, Message message) {
        String correlationId = null;

        if (message.getMessageProperties() != null &&
                message.getMessageProperties().getHeaders() != null) {
            Object cid = message.getMessageProperties().getHeaders().get("X-Correlation-Id");
            if (cid != null) {
                correlationId = cid.toString();
            }
        }

        if (correlationId == null || correlationId.isBlank()) {
            correlationId = event.getCorrelationId();
        }

        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
        }

        try {
            UUID eventId = event.getEventId();

            if (eventId == null) {
                log.error("Evento inválido: eventId viene null. orderId={}, correlationId={}",
                        event.getOrderId(), correlationId);
                return;
            }

            log.info("Recibido evento order.created: eventId={}, orderId={}, correlationId={}",
                    eventId, event.getOrderId(), correlationId);

            if (event.getItems() == null || event.getItems().isEmpty()) {
                log.error("Evento order.created con items inválidos: eventId={}, correlationId={}",
                        eventId, correlationId);
                return;
            }

            boolean processed = idempotencyService.executeIdempotent(eventId, () -> processItems(event));

            if (!processed) {
                log.info("Evento {} ya procesado, ignorado", eventId);
            }

        } finally {
            MDC.clear();
        }
    }

    private void processItems(OrderCreatedEvent event) {
        var items = event.getItems();

        for (var item : items) {
            try {
                log.info("Descontando stock: productId={}, quantity={}, eventId={}",
                        item.getProductId(), item.getQuantity(), event.getEventId());

                catalogService.subtractStock(item.getProductId(), item.getQuantity());

            } catch (Exception e) {
                log.error("Error al procesar item: productId={}, quantity={}, eventId={}",
                        item.getProductId(), item.getQuantity(), event.getEventId(), e);
                throw new RuntimeException("Error procesando item", e);
            }
        }

        log.info("Evento {} procesado completamente. Items procesados: {}",
                event.getEventId(), items.size());
    }
}