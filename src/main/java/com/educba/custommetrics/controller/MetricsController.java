package com.educba.custommetrics.controller;

import com.educba.custommetrics.service.CacheMetricService;
import com.educba.custommetrics.service.CustomGaugeService;
import com.educba.custommetrics.service.EduCbaLoginService;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller demonstrating interaction with custom metrics services.
 *
 * Provides endpoints to:
 * 1. Simulate login attempts (affects counter metrics)
 * 2. Manage active users (affects gauge metrics)
 * 3. Perform cache operations (affects cache metrics)
 * 4. View current metric values
 *
 * @author EduCBA
 */
@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
@Slf4j
public class MetricsController {

    private final EduCbaLoginService loginService;
    private final CustomGaugeService gaugeService;
    private final CacheMetricService cacheService;

    // ==========================================
    // Login Metrics Endpoints
    // ==========================================

    /**
     * Simulate a login attempt.
     * POST /api/metrics/login?username=xxx&password=xxx
     */
    @PostMapping("/login")
    @Timed(value = "login.attempt.timer", description = "Time taken for login attempt")
    public ResponseEntity<Map<String, Object>> attemptLogin(
            @RequestParam String username,
            @RequestParam String password) {

        boolean success = loginService.loginStatus(username, password);

        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("username", username);
        response.put("message", success ? "Login successful" : "Invalid credentials");
        response.put("currentSuccessCount", loginService.getSuccessCount());
        response.put("currentFailureCount", loginService.getFailureCount());
        response.put("metricsEndpoint", "/actuator/metrics/counter.login.success");

        return ResponseEntity.ok(response);
    }

    /**
     * Get current login statistics.
     * GET /api/metrics/login/stats
     */
    @GetMapping("/login/stats")
    public ResponseEntity<Map<String, Object>> getLoginStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("successCount", loginService.getSuccessCount());
        stats.put("failureCount", loginService.getFailureCount());
        stats.put("totalAttempts", loginService.getTotalCount());
        stats.put("successRate", calculateSuccessRate());
        return ResponseEntity.ok(stats);
    }

    private double calculateSuccessRate() {
        double total = loginService.getTotalCount();
        if (total == 0) return 0;
        return (loginService.getSuccessCount() / total) * 100;
    }

    // ==========================================
    // Gauge Metrics Endpoints
    // ==========================================

    /**
     * Simulate user login (increments active users gauge).
     * POST /api/metrics/users/login
     */
    @PostMapping("/users/login")
    public ResponseEntity<Map<String, Object>> userLogin() {
        gaugeService.userLoggedIn();

        Map<String, Object> response = new HashMap<>();
        response.put("action", "User logged in");
        response.put("activeUsers", gaugeService.getActiveUserCount());
        response.put("metricsEndpoint", "/actuator/metrics/gauge.active.users");

        return ResponseEntity.ok(response);
    }

    /**
     * Simulate user logout (decrements active users gauge).
     * POST /api/metrics/users/logout
     */
    @PostMapping("/users/logout")
    public ResponseEntity<Map<String, Object>> userLogout() {
        gaugeService.userLoggedOut();

        Map<String, Object> response = new HashMap<>();
        response.put("action", "User logged out");
        response.put("activeUsers", gaugeService.getActiveUserCount());

        return ResponseEntity.ok(response);
    }

    /**
     * Get current gauge values.
     * GET /api/metrics/gauges
     */
    @GetMapping("/gauges")
    public ResponseEntity<Map<String, Object>> getGaugeValues() {
        Map<String, Object> gauges = new HashMap<>();
        gauges.put("activeUsers", gaugeService.getActiveUserCount());
        gauges.put("queueSize", gaugeService.getQueueSize());
        gauges.put("systemLoad", gaugeService.getSystemLoad() + "%");
        return ResponseEntity.ok(gauges);
    }

    /**
     * Add item to queue (increments queue size gauge).
     * POST /api/metrics/queue/add
     */
    @PostMapping("/queue/add")
    public ResponseEntity<Map<String, Object>> addToQueue() {
        gaugeService.addToQueue();

        Map<String, Object> response = new HashMap<>();
        response.put("action", "Item added to queue");
        response.put("queueSize", gaugeService.getQueueSize());

        return ResponseEntity.ok(response);
    }

    /**
     * Remove item from queue (decrements queue size gauge).
     * POST /api/metrics/queue/remove
     */
    @PostMapping("/queue/remove")
    public ResponseEntity<Map<String, Object>> removeFromQueue() {
        gaugeService.removeFromQueue();

        Map<String, Object> response = new HashMap<>();
        response.put("action", "Item removed from queue");
        response.put("queueSize", gaugeService.getQueueSize());

        return ResponseEntity.ok(response);
    }

    /**
     * Set system load percentage.
     * POST /api/metrics/load?value=50
     */
    @PostMapping("/load")
    public ResponseEntity<Map<String, Object>> setSystemLoad(@RequestParam int value) {
        gaugeService.setSystemLoad(value);

        Map<String, Object> response = new HashMap<>();
        response.put("action", "System load updated");
        response.put("systemLoad", gaugeService.getSystemLoad() + "%");

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // Cache Metrics Endpoints
    // ==========================================

    /**
     * Get user by ID (demonstrates cache hits/misses).
     * GET /api/metrics/cache/user/1
     */
    @GetMapping("/cache/user/{id}")
    @Timed(value = "cache.user.lookup", description = "Time for user cache lookup")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable Long id) {
        long start = System.currentTimeMillis();
        String user = cacheService.getUserById(id);
        long duration = System.currentTimeMillis() - start;

        Map<String, Object> response = new HashMap<>();
        response.put("userId", id);
        response.put("userName", user);
        response.put("lookupTimeMs", duration);
        response.put("note", duration < 50 ? "Cache HIT (fast)" : "Cache MISS (slow - 100ms simulated)");
        response.put("cacheMetrics", "/actuator/metrics/cache.gets?tag=cache:users");

        return ResponseEntity.ok(response);
    }

    /**
     * Get product by ID (demonstrates cache hits/misses).
     * GET /api/metrics/cache/product/1
     */
    @GetMapping("/cache/product/{id}")
    @Timed(value = "cache.product.lookup", description = "Time for product cache lookup")
    public ResponseEntity<Map<String, Object>> getProduct(@PathVariable Long id) {
        long start = System.currentTimeMillis();
        String product = cacheService.getProductById(id);
        long duration = System.currentTimeMillis() - start;

        Map<String, Object> response = new HashMap<>();
        response.put("productId", id);
        response.put("productName", product);
        response.put("lookupTimeMs", duration);
        response.put("note", duration < 50 ? "Cache HIT (fast)" : "Cache MISS (slow - 100ms simulated)");

        return ResponseEntity.ok(response);
    }

    /**
     * Clear all caches.
     * POST /api/metrics/cache/clear
     */
    @PostMapping("/cache/clear")
    public ResponseEntity<Map<String, Object>> clearCaches() {
        cacheService.clearUserCache();
        cacheService.clearProductCache();

        Map<String, Object> response = new HashMap<>();
        response.put("action", "All caches cleared");
        response.put("note", "Next lookups will be cache misses");

        return ResponseEntity.ok(response);
    }

    /**
     * Perform batch cache operations to generate metrics.
     * POST /api/metrics/cache/simulate
     */
    @PostMapping("/cache/simulate")
    public ResponseEntity<Map<String, Object>> simulateCacheOperations() {
        cacheService.performCacheOperations();

        Map<String, Object> response = new HashMap<>();
        response.put("action", "Cache operations simulated");
        response.put("operations", "Multiple gets performed to generate cache metrics");
        response.put("checkMetrics", "/actuator/metrics/cache.gets");

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // Summary Endpoint
    // ==========================================

    /**
     * Get summary of all custom metrics.
     * GET /api/metrics/summary
     */
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getMetricsSummary() {
        Map<String, Object> summary = new HashMap<>();

        // Login metrics
        Map<String, Object> loginMetrics = new HashMap<>();
        loginMetrics.put("successCount", loginService.getSuccessCount());
        loginMetrics.put("failureCount", loginService.getFailureCount());
        loginMetrics.put("totalAttempts", loginService.getTotalCount());
        summary.put("loginMetrics", loginMetrics);

        // Gauge metrics
        Map<String, Object> gaugeMetrics = new HashMap<>();
        gaugeMetrics.put("activeUsers", gaugeService.getActiveUserCount());
        gaugeMetrics.put("queueSize", gaugeService.getQueueSize());
        gaugeMetrics.put("systemLoad", gaugeService.getSystemLoad());
        summary.put("gaugeMetrics", gaugeMetrics);

        // Actuator endpoints
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("allMetrics", "/actuator/metrics");
        endpoints.put("loginSuccess", "/actuator/metrics/counter.login.success");
        endpoints.put("loginFailure", "/actuator/metrics/counter.login.failure");
        endpoints.put("activeUsers", "/actuator/metrics/gauge.active.users");
        endpoints.put("queueSize", "/actuator/metrics/gauge.queue.size");
        endpoints.put("systemLoad", "/actuator/metrics/gauge.system.load");
        endpoints.put("cacheMetrics", "/actuator/metrics/cache.gets");
        endpoints.put("customEndpoint", "/actuator/educba");
        endpoints.put("allEndpoints", "/actuator/allendpoints");
        endpoints.put("health", "/actuator/health");
        summary.put("actuatorEndpoints", endpoints);

        return ResponseEntity.ok(summary);
    }
}
