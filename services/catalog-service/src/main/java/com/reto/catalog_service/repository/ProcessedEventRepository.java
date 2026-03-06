package com.reto.catalog_service.repository;

import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ProcessedEventRepository {
    private final ConcurrentHashMap<String, Instant> processedEvents = new ConcurrentHashMap<>();

    public boolean alreadyProcessed(String eventId) {
        return processedEvents.containsKey(eventId);
    }

    public boolean markProcessed(String eventId) {
        Instant now = Instant.now();
        return processedEvents.putIfAbsent(eventId, now) == null;
    }

    public Instant getProcessedTime(String eventId) {
        return processedEvents.get(eventId);
    }

    public void clear() {
        processedEvents.clear();
    }

    public void remove(String eventId) {
        processedEvents.remove(eventId);
    }
}
