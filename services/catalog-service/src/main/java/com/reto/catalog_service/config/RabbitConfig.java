package com.reto.catalog_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//@Configuration
public class RabbitConfig {

    public static final String EXCHANGE_ORDERS = "orders.events";
    public static final String QUEUE_CATALOG_ORDER_CREATED = "catalog.order.created";
    public static final String ROUTING_KEY_ORDER_CREATED = "order.created";

    @Bean
    public TopicExchange ordersExchange() {
        return new TopicExchange(EXCHANGE_ORDERS);
    }

    @Bean
    public Queue catalogOrderCreatedQueue() {
        // durable=true asegura que la cola persista si RabbitMQ se reinicia
        return QueueBuilder.durable(QUEUE_CATALOG_ORDER_CREATED).build();
    }

    @Bean
    public Binding bindingCatalogQueue(Queue catalogOrderCreatedQueue, TopicExchange ordersExchange) {
        return BindingBuilder
                .bind(catalogOrderCreatedQueue)
                .to(ordersExchange)
                .with(ROUTING_KEY_ORDER_CREATED);
    }

    // Este bean es la CLAVE: le dice a Spring AMQP que deserialice los mensajes
    // como JSON
    @Bean
    public MessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jackson2JsonMessageConverter());
        return template;
    }
}
