package com.reto.order_service.repository;

import com.reto.order_service.model.Order;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(String id);
}