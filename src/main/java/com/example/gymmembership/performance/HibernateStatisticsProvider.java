package com.example.gymmembership.performance;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Component;

@Component
public class HibernateStatisticsProvider {

    private final EntityManagerFactory entityManagerFactory;

    public HibernateStatisticsProvider(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    public Statistics statistics() {
        return entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    }

    public void clear() {
        statistics().clear();
    }

    public PerformanceMetrics snapshot() {
        Statistics statistics = statistics();
        return new PerformanceMetrics(
                statistics.getPrepareStatementCount(),
                statistics.getEntityLoadCount(),
                statistics.getCollectionFetchCount(),
                statistics.getSecondLevelCacheHitCount(),
                statistics.getSecondLevelCacheMissCount(),
                statistics.getQueryCacheHitCount(),
                statistics.getQueryCacheMissCount()
        );
    }
}
