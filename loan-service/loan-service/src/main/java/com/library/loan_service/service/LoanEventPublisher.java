
package com.library.loan_service.service;

import com.library.loan_service.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class LoanEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public LoanEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishLoanCreated(Long loanId, Long userId, Long bookId) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "LOAN_CREATED");
        event.put("loanId", loanId);
        event.put("userId", userId);
        event.put("bookId", bookId);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.LOAN_CREATED_KEY,
                event
        );
    }

    public void publishLoanReturned(Long loanId, Long userId, Long bookId) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "LOAN_RETURNED");
        event.put("loanId", loanId);
        event.put("userId", userId);
        event.put("bookId", bookId);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.LOAN_RETURNED_KEY,
                event
        );
    }
}
