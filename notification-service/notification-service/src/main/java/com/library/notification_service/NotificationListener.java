
package com.library.notification_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NotificationListener {

    private static final Logger logger =
            LoggerFactory.getLogger(NotificationListener.class);

    @RabbitListener(queues = "library.notifications")
    public void receiveNotification(Map<String, Object> event) {

        String eventType = String.valueOf(event.get("eventType"));

        if ("LOAN_CREATED".equals(eventType)) {

            logger.info("========== NEW LOAN ==========");
            logger.info("Loan ID: {}", event.get("loanId"));
            logger.info("User ID: {}", event.get("userId"));
            logger.info("Book ID: {}", event.get("bookId"));

        } else if ("LOAN_RETURNED".equals(eventType)) {

            logger.info("========== BOOK RETURNED ==========");
            logger.info("Loan ID: {}", event.get("loanId"));
            logger.info("User ID: {}", event.get("userId"));
            logger.info("Book ID: {}", event.get("bookId"));

        } else {
            logger.info("Unknown notification event: {}", event);
        }
    }
}
