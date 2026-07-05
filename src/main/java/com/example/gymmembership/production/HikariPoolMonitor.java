package com.example.gymmembership.production;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class HikariPoolMonitor {

    private final MeterRegistry meterRegistry;

    public HikariPoolMonitor(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public HikariPoolSnapshot snapshot() {
        return new HikariPoolSnapshot(
                gauge("hikaricp.connections.active"),
                gauge("hikaricp.connections.idle"),
                gauge("hikaricp.connections.pending"),
                gauge("hikaricp.connections.max")
        );
    }

    private double gauge(String name) {
        var meter = meterRegistry.find(name).gauge();
        return meter == null ? 0.0 : meter.value();
    }
}
