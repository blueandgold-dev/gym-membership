package com.example.gymmembership.performance;

public record PerformanceMetrics(
        long sqlStatements,
        long entityLoads,
        long collectionFetches,
        long secondLevelCacheHits,
        long secondLevelCacheMisses,
        long queryCacheHits,
        long queryCacheMisses
) {
}
