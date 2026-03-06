package com.reto.order_service.client;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.Map;

@Service
public class StockClient {

    private final RestTemplate restTemplate;

    public StockClient(RestTemplate restTemplate){
        this.restTemplate = restTemplate;
    }

    public Map checkStock(Map request, String correlationId) {

    String url = "http://localhost:8082/stock/check";

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("X-Correlation-Id", correlationId);

    HttpEntity<Map> entity = new HttpEntity<>(request, headers);

    ResponseEntity<Map> response =
            restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);

    return response.getBody();
    }
}