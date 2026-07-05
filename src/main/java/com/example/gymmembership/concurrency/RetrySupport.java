package com.example.gymmembership.concurrency;

import org.springframework.dao.TransientDataAccessException;

import java.util.function.Supplier;

public class RetrySupport {

    public <T> T retryTransientDatabaseFailure(Supplier<T> operation) {
        int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return operation.get();
            } catch (TransientDataAccessException ex) {
                if (attempt == maxAttempts) {
                    throw ex;
                }
                sleepBeforeRetry(attempt);
            }
        }

        throw new IllegalStateException("Retry failed");
    }

    private void sleepBeforeRetry(int attempt) {
        try {
            Thread.sleep(attempt * 200L);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Retry interrupted", ex);
        }
    }
}
