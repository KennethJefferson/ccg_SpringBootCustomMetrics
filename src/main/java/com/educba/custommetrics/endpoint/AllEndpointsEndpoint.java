package com.educba.custommetrics.endpoint;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.endpoint.ExposableEndpoint;
import org.springframework.boot.actuate.endpoint.web.ExposableWebEndpoint;
import org.springframework.boot.actuate.endpoint.web.WebEndpointsSupplier;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Custom endpoint that lists all available actuator endpoints.
 *
 * This demonstrates the AbstractEndpoint pattern from the tutorial,
 * adapted for Spring Boot 3.x which uses the newer @Endpoint annotation system.
 *
 * Access via: GET /actuator/allendpoints
 *
 * Key features:
 * - Lists all registered web endpoints
 * - Shows endpoint IDs and their enabled status
 * - Provides a consolidated view of all actuator functionality
 *
 * @author EduCBA
 */
@Component
@Endpoint(id = "allendpoints")
public class AllEndpointsEndpoint {

    private final WebEndpointsSupplier webEndpointsSupplier;

    @Autowired
    public AllEndpointsEndpoint(WebEndpointsSupplier webEndpointsSupplier) {
        this.webEndpointsSupplier = webEndpointsSupplier;
    }

    /**
     * Returns a list of all available endpoints.
     *
     * This is the invoke() method equivalent from the tutorial's
     * AbstractEndpoint extension example.
     */
    @ReadOperation
    public Map<String, Object> getAllEndpoints() {
        Map<String, Object> result = new HashMap<>();

        // Get all web endpoints
        Collection<ExposableWebEndpoint> endpoints = webEndpointsSupplier.getEndpoints();

        // Extract endpoint information
        List<Map<String, Object>> endpointList = endpoints.stream()
                .map(this::mapEndpointInfo)
                .sorted(Comparator.comparing(m -> (String) m.get("id")))
                .collect(Collectors.toList());

        result.put("totalEndpoints", endpointList.size());
        result.put("endpoints", endpointList);
        result.put("baseUrl", "/actuator");
        result.put("description", "All available Actuator endpoints in this application");

        // Add custom endpoints highlight
        List<String> customEndpoints = endpointList.stream()
                .filter(ep -> isCustomEndpoint((String) ep.get("id")))
                .map(ep -> (String) ep.get("id"))
                .collect(Collectors.toList());

        result.put("customEndpoints", customEndpoints);
        result.put("customEndpointsCount", customEndpoints.size());

        return result;
    }

    /**
     * Maps endpoint to a readable info map.
     */
    private Map<String, Object> mapEndpointInfo(ExposableWebEndpoint endpoint) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("id", endpoint.getEndpointId().toString());
        info.put("path", "/actuator/" + endpoint.getEndpointId().toString());
        info.put("operations", endpoint.getOperations().size());
        info.put("isCustom", isCustomEndpoint(endpoint.getEndpointId().toString()));
        return info;
    }

    /**
     * Checks if an endpoint is a custom one (not built into Spring Boot).
     */
    private boolean isCustomEndpoint(String endpointId) {
        // List of built-in Spring Boot Actuator endpoints
        Set<String> builtInEndpoints = Set.of(
                "beans", "caches", "conditions", "configprops", "env",
                "health", "heapdump", "info", "logfile", "loggers",
                "metrics", "mappings", "prometheus", "scheduledtasks",
                "sessions", "shutdown", "startup", "threaddump"
        );

        return !builtInEndpoints.contains(endpointId.toLowerCase());
    }
}
