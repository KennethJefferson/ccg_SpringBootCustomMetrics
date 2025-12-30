package com.educba.custommetrics.endpoint;

import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.endpoint.annotation.Selector;
import org.springframework.boot.actuate.endpoint.annotation.WriteOperation;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Custom Actuator Endpoint demonstrating how to create your own endpoints.
 *
 * This implements the Endpoint interface pattern shown in the tutorial.
 * Custom endpoints are accessed at: /actuator/{endpoint-id}
 *
 * For this endpoint: /actuator/educba
 *
 * Key concepts:
 * 1. @Endpoint annotation with id defines the endpoint URL
 * 2. @ReadOperation handles GET requests
 * 3. @WriteOperation handles POST requests
 * 4. @Selector allows path parameters
 *
 * Configuration notes:
 * - Endpoints are enabled/disabled in application.properties
 * - Sensitivity controls whether authentication is required
 *
 * @author EduCBA
 */
@Component
@Endpoint(id = "educba")
public class EduCbaCustomEndpoint {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Main endpoint operation - returns list of information about this endpoint.
     *
     * Access via GET /actuator/educba
     *
     * This is the invoke() method equivalent from the tutorial.
     */
    @ReadOperation
    public List<String> getEndpointInfo() {
        List<String> dataList = new ArrayList<>();

        dataList.add("This is EduCBA Custom Endpoint");
        dataList.add("This endpoint demonstrates custom Actuator endpoint creation");
        dataList.add("Endpoint ID: educba");
        dataList.add("Endpoint has been enabled");
        dataList.add("Current Time: " + LocalDateTime.now().format(formatter));
        dataList.add("Available sub-endpoints: /actuator/educba/status, /actuator/educba/details");

        return dataList;
    }

    /**
     * Get detailed endpoint information as a structured object.
     *
     * Access via GET /actuator/educba/details
     */
    @ReadOperation
    public Map<String, Object> getDetails(@Selector String operation) {
        Map<String, Object> details = new HashMap<>();

        switch (operation.toLowerCase()) {
            case "status":
                details.put("status", "RUNNING");
                details.put("uptime", System.currentTimeMillis());
                details.put("timestamp", LocalDateTime.now().format(formatter));
                details.put("version", "1.0.0");
                break;

            case "details":
                details.put("id", "educba");
                details.put("description", "Custom EduCBA Actuator Endpoint");
                details.put("author", "EduCBA Spring Boot Tutorial");
                details.put("enabled", true);
                details.put("sensitive", false);
                details.put("features", List.of(
                        "Custom metrics tracking",
                        "Login attempt monitoring",
                        "Cache statistics",
                        "Gauge measurements"
                ));
                break;

            case "metrics-summary":
                details.put("availableMetrics", List.of(
                        "counter.login.success",
                        "counter.login.failure",
                        "counter.login.total",
                        "gauge.active.users",
                        "gauge.queue.size",
                        "gauge.system.load"
                ));
                details.put("metricsEndpoint", "/actuator/metrics");
                details.put("howToAccess", "GET /actuator/metrics/{metric-name}");
                break;

            default:
                details.put("error", "Unknown operation: " + operation);
                details.put("availableOperations", List.of("status", "details", "metrics-summary"));
        }

        return details;
    }

    /**
     * Write operation to demonstrate POST capability.
     *
     * Access via POST /actuator/educba
     * Body: { "message": "your message" }
     */
    @WriteOperation
    public Map<String, String> logMessage(String message) {
        Map<String, String> response = new HashMap<>();
        response.put("received", message != null ? message : "No message provided");
        response.put("timestamp", LocalDateTime.now().format(formatter));
        response.put("status", "Message logged successfully");
        return response;
    }
}
