package com.example.gymmembership.production;

import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class TransientFailureRetrySupport {

    public <T> T retry(String operationName, Supplier<T> operation) {
        int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return operation.get();
            } catch (RuntimeException ex) {
                if (!isRetryable(ex) || attempt == maxAttempts) {
                    throw ex;
                }
                sleepWithBackoff(attempt);
            }
        }

        throw new IllegalStateException("Unreachable retry path for " + operationName);
    }

    public void retry(String operationName, Runnable operation) {
        retry(operationName, () -> {
            operation.run();
            return null;
        });
    }

    private boolean isRetryable(RuntimeException ex) {
        return ex instanceof CannotAcquireLockException
                || ex instanceof DeadlockLoserDataAccessException
                || ex instanceof QueryTimeoutException
                || ex instanceof TransientDataAccessException;
    }

    private void sleepWithBackoff(int attempt) {
        try {
            Thread.sleep(100L * attempt);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Retry interrupted", ex);
        }
    }
}
