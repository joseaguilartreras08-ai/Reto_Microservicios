package com.reto.order_service.service;

import com.reto.order_service.dto.CreateOrderRequest;
import com.reto.order_service.model.Order;
import com.reto.order_service.model.OrderItem;
import com.reto.order_service.model.OrderStatus;
import com.reto.order_service.repository.OrderRepository;
import org.springframework.stereotype.Service;
import com.reto.order_service.exception.OrderNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order createOrder(CreateOrderRequest request) {
        if (request == null || request.items() == null || request.items().isEmpty()) {
        throw new IllegalArgumentException("La orden debe contener al menos un item");
        }
        String orderId = UUID.randomUUID().toString();

       
        List<OrderItem> items = request.items().stream()
                .map(dto -> new OrderItem(
                        dto.productId(),
                        dto.quantity(),
                        BigDecimal.ZERO 
                )).collect(Collectors.toList());

        
        Order order = new Order(
                orderId,
                items,
                BigDecimal.ZERO, 
                OrderStatus.CREATED,
                LocalDateTime.now()
        );

        
        return orderRepository.save(order);
    }

    public Order getOrderById(String id) {
    return orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException("Orden no encontrada con ID: " + id));
    }
}