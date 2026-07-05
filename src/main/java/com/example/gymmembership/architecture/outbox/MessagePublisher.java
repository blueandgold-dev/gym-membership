package com.example.gymmembership.architecture.outbox;

public interface MessagePublisher {

    void publish(String eventType, String payload);
}
