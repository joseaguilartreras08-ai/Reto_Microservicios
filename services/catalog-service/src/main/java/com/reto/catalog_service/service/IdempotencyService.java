package com.reto.catalog_service.service;

import com.reto.catalog_service.domain.ProcessedEvent;
import com.reto.catalog_service.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class IdempotencyService {

    private static final Logger log = LoggerFactory.getLogger(IdempotencyService.class);
    private final ProcessedEventRepository processedEventRepository;

    public IdempotencyService(ProcessedEventRepository processedEventRepository) {
        this.processedEventRepository = processedEventRepository;
    }

    @Transactional
    public boolean executeIdempotent(UUID eventId, Runnable operation) {
        if (eventId == null) {
            throw new IllegalArgumentException("eventId no puede ser null");
        }

        String eventIdStr = eventId.toString();

        try {
            processedEventRepository.save(new ProcessedEvent(eventIdStr));
        } catch (DataIntegrityViolationException e) {
            log.warn("Este evento ya fue procesado: {}", eventIdStr);
            return false;
        }

        try {
            operation.run();
            log.info("Evento procesado exitosamente: {}", eventIdStr);
            return true;
        } catch (Exception e) {
            processedEventRepository.deleteById(eventIdStr);
            throw e;
        }
    }

    public boolean isProcessed(UUID eventId) {
        if (eventId == null) {
            return false;
        }
        return processedEventRepository.existsById(eventId.toString());
    }
}