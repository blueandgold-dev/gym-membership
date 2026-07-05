package com.example.gymmembership.production;

public record HikariPoolSnapshot(
        double activeConnections,
        double idleConnections,
        double pendingConnections,
        double maxConnections
) {
    public boolean isUnderPressure() {
        return activeConnections >= maxConnections && pendingConnections > 0;
    }
}
