package com.example.gymmembership.error;

import com.example.gymmembership.concurrency.DuplicateActiveMembershipException;
import com.example.gymmembership.concurrency.MembershipConflictException;
import com.example.gymmembership.concurrency.MembershipLockedException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler({
            MemberNotFoundException.class,
            MembershipNotFoundException.class,
            MembershipPlanNotFoundException.class
    })
    ResponseEntity<ApiError> handleNotFound(RuntimeException ex) {
        return error(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler({
            DuplicateMemberEmailException.class,
            DuplicateActiveMembershipException.class,
            MembershipConflictException.class,
            ObjectOptimisticLockingFailureException.class
    })
    ResponseEntity<ApiError> handleConflict(RuntimeException ex) {
        return error(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(MembershipLockedException.class)
    ResponseEntity<ApiError> handleLocked(MembershipLockedException ex) {
        return error(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    ResponseEntity<ApiError> handleBadRequest(RuntimeException ex) {
        return error(HttpStatus.BAD_REQUEST, ex);
    }

    private ResponseEntity<ApiError> error(HttpStatus status, RuntimeException ex) {
        return ResponseEntity.status(status).body(new ApiError(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage()
        ));
    }
}
