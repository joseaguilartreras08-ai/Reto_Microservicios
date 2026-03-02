package com.celula2.api_gateway.security;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.util.function.Predicate;

/**
 * Decide qué rutas requieren seguridad (JWT).
 * En este Sprint 1 solo protegemos /orders/**.
 */

@Component
public class RouteValidator {
     // Si la ruta inicia con /orders => es segura (requiere token)
    public final Predicate<ServerWebExchange> isSecured =
            exchange -> exchange.getRequest().getURI().getPath().startsWith("/orders");
}