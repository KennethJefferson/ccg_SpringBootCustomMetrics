package com.educba.custommetrics.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service demonstrating cache metrics integration with Spring Boot Actuator.
 *
 * When caching is enabled, Spring Boot Actuator automatically exposes cache metrics:
 * - cache.size: Current size of the cache
 * - cache.gets: Number of cache gets (hits + misses)
 * - cache.puts: Number of entries added to cache
 * - cache.evictions: Number of cache evictions
 *
 * To view cache metrics:
 * - /actuator/metrics/cache.gets?tag=cache:users
 * - /actuator/metrics/cache.size
 *
 * Cache names configured: users, products, sessions
 *
 * @author EduCBA
 */
@Service
@Slf4j
public class CacheMetricService {

    // Simulated database of users
    private final Map<Long, String> userDatabase = new HashMap<>();
    private final Map<Long, String> productDatabase = new HashMap<>();

    public CacheMetricService() {
        // Initialize with sample data
        userDatabase.put(1L, "John Doe");
        userDatabase.put(2L, "Jane Smith");
        userDatabase.put(3L, "Bob Johnson");
        userDatabase.put(4L, "Alice Williams");
        userDatabase.put(5L, "Charlie Brown");

        productDatabase.put(1L, "Laptop");
        productDatabase.put(2L, "Smartphone");
        productDatabase.put(3L, "Tablet");
        productDatabase.put(4L, "Headphones");
        productDatabase.put(5L, "Monitor");
    }

    /**
     * Retrieves user by ID with caching enabled.
     * First call will be a cache miss, subsequent calls will be cache hits.
     *
     * The cache metrics will track:
     * - cache.gets{cache=users,result=hit}: Cache hits
     * - cache.gets{cache=users,result=miss}: Cache misses
     */
    @Cacheable(value = "users", key = "#userId")
    public String getUserById(Long userId) {
        log.info("Cache MISS - Fetching user {} from database", userId);
        simulateSlowDatabaseCall();
        return userDatabase.getOrDefault(userId, "Unknown User");
    }

    /**
     * Retrieves product by ID with caching enabled.
     */
    @Cacheable(value = "products", key = "#productId")
    public String getProductById(Long productId) {
        log.info("Cache MISS - Fetching product {} from database", productId);
        simulateSlowDatabaseCall();
        return productDatabase.getOrDefault(productId, "Unknown Product");
    }

    /**
     * Clears the user cache.
     * This will increment cache.evictions metric.
     */
    @CacheEvict(value = "users", allEntries = true)
    public void clearUserCache() {
        log.info("User cache cleared - eviction metric will increase");
    }

    /**
     * Clears the product cache.
     */
    @CacheEvict(value = "products", allEntries = true)
    public void clearProductCache() {
        log.info("Product cache cleared - eviction metric will increase");
    }

    /**
     * Simulates a slow database call (100ms delay).
     * This makes cache hits noticeably faster than cache misses.
     */
    private void simulateSlowDatabaseCall() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Performs multiple cache operations to generate metrics data.
     * Call this to populate cache metrics for demonstration.
     */
    public void performCacheOperations() {
        log.info("Performing cache operations to generate metrics...");

        // First calls - cache misses
        getUserById(1L);
        getUserById(2L);
        getProductById(1L);

        // Second calls - cache hits
        getUserById(1L);  // Hit
        getUserById(2L);  // Hit
        getUserById(1L);  // Hit
        getProductById(1L); // Hit

        // More misses
        getUserById(3L);
        getUserById(4L);

        // More hits
        getUserById(3L);  // Hit
        getUserById(4L);  // Hit

        log.info("Cache operations completed. Check /actuator/metrics for cache.* metrics");
    }
}
