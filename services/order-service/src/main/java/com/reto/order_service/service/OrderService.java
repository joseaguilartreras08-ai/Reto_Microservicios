package com.reto.order_service.service;

import com.reto.order_service.dto.CreateOrderRequest;
import com.reto.order_service.exception.OrderNotFoundException;
import com.reto.order_service.model.Order;
import com.reto.order_service.model.OrderItem;
import com.reto.order_service.model.OrderStatus;
import com.reto.order_service.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request, Map<String, Integer> pricesByProductId) {
        if (request == null || request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("La orden debe contener al menos un item");
        }

        List<OrderItem> items = request.items().stream()
                .map(dto -> {
                    Integer price = pricesByProductId.get(dto.productId());

                    if (price == null) {
                        throw new IllegalArgumentException("No se encontró precio para el producto: " + dto.productId());
                    }

                    return new OrderItem(
                            dto.productId(),
                            dto.quantity(),
                            BigDecimal.valueOf(price)
                    );
                })
                .collect(Collectors.toList());

        BigDecimal total = items.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order();
        order.setItems(items);
        order.setTotal(total);
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrderById(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Orden no encontrada con ID: " + id));
    }
}