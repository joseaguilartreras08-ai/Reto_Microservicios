package com.reto.catalog_service.service;

import com.reto.catalog_service.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class IdempotencyService {

    private static final Logger log = LoggerFactory.getLogger(IdempotencyService.class);
    private final ProcessedEventRepository processedEventRepository;

    public IdempotencyService(ProcessedEventRepository processedEventRepository) {
        this.processedEventRepository = processedEventRepository;
    }

    public boolean executeIdempotent(UUID eventId, Runnable operation) {
        String eventIdStr = eventId.toString();

        boolean isFirstTime = processedEventRepository.markProcessed(eventIdStr);

        // Si NO es primera vez (ya estaba procesado), ignorar
        if (!isFirstTime) {
            log.warn("Este evento ya ha sido procesado: {}", eventIdStr);
            return false;
        }

        // Es primera vez, ejecutar
        try {
            log.info("Procesando evento por primera vez: {}", eventIdStr);
            operation.run();
            log.info("Evento procesado exitosamente: {}", eventIdStr);
            return true;
        } catch (Exception e) {
            log.error("Error al procesar el evento: {}", eventIdStr, e);
            processedEventRepository.remove(eventIdStr);
            throw e;
        }
    }

    public boolean isProcessed(UUID eventId) {
        return processedEventRepository.alreadyProcessed(eventId.toString());
    }
}
