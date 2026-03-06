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
        // Extraer correlationId de los headers del mensaje
        String correlationId = null;
        if (message.getMessageProperties() != null &&
                message.getMessageProperties().getHeaders() != null) {
            Object cid = message.getMessageProperties().getHeaders().get("X-Correlation-Id");
            if (cid != null) {
                correlationId = cid.toString();
            }
        }

        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
        }

        try {
            UUID eventId = event.getEventId();
            log.info("Recibido evento order.created: eventId={}, orderId={}, correlationId={}",
                    eventId,
                    event.getPayload() != null ? event.getPayload().getOrderId() : "null",
                    correlationId);

            if (event.getPayload() == null || event.getPayload().getItems() == null) {
                log.error("Evento order.created con payload inválido: eventId={}, correlationId={}",
                        eventId, correlationId);
                return;
            }

            boolean processed = idempotencyService.executeIdempotent(eventId, () -> {
                processItems(event);
            });

            if (!processed) {
                log.info("Evento {} ya procesado, ignorado", eventId);
            }

        } finally {
            MDC.clear();
        }
    }

    private void processItems(OrderCreatedEvent event) {
        var items = event.getPayload().getItems();

        for (var item : items) {
            try {
                // Not that in this specific repo it's passing Long IDs as String
                catalogService.subtractStock(item.getProductId().toString(), item.getQuantity());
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
