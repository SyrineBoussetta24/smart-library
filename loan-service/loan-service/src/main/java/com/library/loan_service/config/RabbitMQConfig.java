
package com.library.loan_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "library.exchange";
    public static final String QUEUE = "library.notifications";
    public static final String LOAN_CREATED_KEY = "loan.created";
    public static final String LOAN_RETURNED_KEY = "loan.returned";

    @Bean
    public DirectExchange libraryExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding loanCreatedBinding() {
        return BindingBuilder.bind(notificationQueue())
                .to(libraryExchange())
                .with(LOAN_CREATED_KEY);
    }

    @Bean
    public Binding loanReturnedBinding() {
        return BindingBuilder.bind(notificationQueue())
                .to(libraryExchange())
                .with(LOAN_RETURNED_KEY);
    }
}
