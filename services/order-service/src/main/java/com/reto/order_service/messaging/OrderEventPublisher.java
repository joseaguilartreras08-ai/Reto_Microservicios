package com.reto.order_service.messaging;

import com.reto.order_service.config.RabbitConfig;
import com.reto.order_service.dto.OrderCreatedEvent;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public OrderEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishOrderCreated(OrderCreatedEvent event) {
        System.out.println(
                "publish order.created -> orderId=" + event.getOrderId()
                        + ", correlationId=" + event.getCorrelationId()
                        + ", eventId=" + event.getEventId()
        );

        MessagePostProcessor processor = message -> {
            message.getMessageProperties().setHeader("X-Correlation-Id", event.getCorrelationId());
            return message;
        };

        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE_ORDERS,
                RabbitConfig.ROUTING_KEY_ORDER_CREATED,
                event,
                processor
        );
    }
}