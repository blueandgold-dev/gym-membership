package com.example.gymmembership.production;

import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;

@Component
public class ProductionPersistenceExceptionTranslator {

    public RuntimeException translate(RuntimeException exception) {
        if (exception instanceof DataIntegrityViolationException) {
            return new BusinessRuleViolationException(
                    "The request violates a data rule."
            );
        }

        if (exception instanceof CannotAcquireLockException) {
            return new ResourceBusyException(
                    "The record is currently being updated. Please retry shortly."
            );
        }

        if (exception instanceof ObjectOptimisticLockingFailureException) {
            return new ConcurrentUpdateException(
                    "The record was changed by another user. Reload and try again."
            );
        }

        if (exception instanceof DataAccessResourceFailureException) {
            return new ServiceUnavailableException(
                    "The database is temporarily unavailable."
            );
        }

        return exception;
    }
}
