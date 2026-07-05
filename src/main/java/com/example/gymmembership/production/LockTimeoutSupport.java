package com.example.gymmembership.production;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class LockTimeoutSupport {

    private final EntityManager entityManager;

    public LockTimeoutSupport(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public void setLocalLockTimeout(String timeout) {
        entityManager.createNativeQuery(
                "set local lock_timeout = '" + sanitize(timeout) + "'"
        ).executeUpdate();
    }

    private String sanitize(String timeout) {
        if (!timeout.matches("[0-9]+(ms|s)")) {
            throw new IllegalArgumentException("Invalid lock timeout");
        }
        return timeout;
    }
}
