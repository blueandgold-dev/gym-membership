package com.example.gymmembership.architecture.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingMessagePublisher implements MessagePublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingMessagePublisher.class);

    @Override
    public void publish(String eventType, String payload) {
        log.info("Publishing outbox event. eventType={}, payload={}", eventType, payload);
    }
}
