# Usage Guide - Spring Boot Custom Metrics Demo

This guide provides detailed instructions for using all features of the Custom Metrics application.

## Getting Started

### Starting the Application

```bash
# Using Maven
mvn spring-boot:run

# Or using the JAR
mvn package
java -jar target/custom-metrics-demo-1.0.0.jar
```

You should see:
```
========================================
  Custom Metrics Demo Application Started!
========================================
  Access endpoints at:
  - Actuator: http://localhost:8080/actuator
  - Metrics:  http://localhost:8080/actuator/metrics
  - Custom:   http://localhost:8080/actuator/educba
  - All Endpoints: http://localhost:8080/actuator/allendpoints
========================================
```

## Using Custom Metrics

### Counter Metrics (Login Tracking)

The application tracks login attempts using Counter metrics.

**1. View Initial Metrics**

```bash
# Check login success counter
curl http://localhost:8080/actuator/metrics/counter.login.success

# Response:
{
  "name": "counter.login.success",
  "measurements": [{"statistic": "COUNT", "value": 5.0}],
  "availableTags": [...]
}
```

**2. Simulate Login Attempts**

```bash
# Successful login (valid credentials: educba/Password@123)
curl -X POST "http://localhost:8080/api/metrics/login?username=educba&password=Password@123"

# Failed login
curl -X POST "http://localhost:8080/api/metrics/login?username=wrong&password=wrong"
```

**3. Check Updated Metrics**

```bash
curl http://localhost:8080/api/metrics/login/stats

# Response:
{
  "successCount": 6.0,
  "failureCount": 3.0,
  "totalAttempts": 9.0,
  "successRate": 66.67
}
```

### Gauge Metrics (Dynamic Values)

Gauges track values that can increase or decrease.

**1. Active Users Gauge**

```bash
# Simulate user login
curl -X POST http://localhost:8080/api/metrics/users/login

# Simulate user logout
curl -X POST http://localhost:8080/api/metrics/users/logout

# Check gauge value
curl http://localhost:8080/actuator/metrics/gauge.active.users
```

**2. Queue Size Gauge**

```bash
# Add items to queue
curl -X POST http://localhost:8080/api/metrics/queue/add
curl -X POST http://localhost:8080/api/metrics/queue/add

# Remove from queue
curl -X POST http://localhost:8080/api/metrics/queue/remove

# Check queue size
curl http://localhost:8080/actuator/metrics/gauge.queue.size
```

**3. System Load Gauge**

```bash
# Set system load to 75%
curl -X POST "http://localhost:8080/api/metrics/load?value=75"

# Check current gauges
curl http://localhost:8080/api/metrics/gauges
```

### Cache Metrics

Demonstrates automatic cache metric collection.

**1. First Call (Cache Miss)**

```bash
curl http://localhost:8080/api/metrics/cache/user/1

# Response shows ~100ms delay (cache miss)
{
  "userId": 1,
  "userName": "John Doe",
  "lookupTimeMs": 102,
  "note": "Cache MISS (slow - 100ms simulated)"
}
```

**2. Second Call (Cache Hit)**

```bash
curl http://localhost:8080/api/metrics/cache/user/1

# Response shows <10ms (cache hit)
{
  "userId": 1,
  "userName": "John Doe",
  "lookupTimeMs": 2,
  "note": "Cache HIT (fast)"
}
```

**3. View Cache Metrics**

```bash
# Cache gets with hit/miss breakdown
curl "http://localhost:8080/actuator/metrics/cache.gets?tag=cache:users"

# All cache metrics
curl http://localhost:8080/actuator/metrics | grep cache
```

**4. Clear Cache**

```bash
curl -X POST http://localhost:8080/api/metrics/cache/clear
```

## Using Custom Endpoints

### EduCBA Custom Endpoint

**1. Basic Info**

```bash
curl http://localhost:8080/actuator/educba

# Response:
[
  "This is EduCBA Custom Endpoint",
  "This endpoint demonstrates custom Actuator endpoint creation",
  "Endpoint ID: educba",
  "Endpoint has been enabled",
  "Current Time: 2024-01-15 10:30:45",
  "Available sub-endpoints: /actuator/educba/status, /actuator/educba/details"
]
```

**2. Status Sub-endpoint**

```bash
curl http://localhost:8080/actuator/educba/status

# Response:
{
  "status": "RUNNING",
  "uptime": 1705312245000,
  "timestamp": "2024-01-15 10:30:45",
  "version": "1.0.0"
}
```

**3. Details Sub-endpoint**

```bash
curl http://localhost:8080/actuator/educba/details

# Response:
{
  "id": "educba",
  "description": "Custom EduCBA Actuator Endpoint",
  "enabled": true,
  "sensitive": false,
  "features": [...]
}
```

**4. Metrics Summary**

```bash
curl http://localhost:8080/actuator/educba/metrics-summary
```

### All Endpoints Endpoint

```bash
curl http://localhost:8080/actuator/allendpoints

# Response:
{
  "totalEndpoints": 18,
  "endpoints": [
    {"id": "beans", "path": "/actuator/beans", "isCustom": false},
    {"id": "educba", "path": "/actuator/educba", "isCustom": true},
    ...
  ],
  "customEndpoints": ["educba", "allendpoints"],
  "customEndpointsCount": 2
}
```

## Health Endpoint

The custom health indicator adds application-specific checks.

```bash
curl http://localhost:8080/actuator/health

# Response:
{
  "status": "UP",
  "components": {
    "custom": {
      "status": "UP",
      "details": {
        "customService": "Available",
        "externalAPI": "Connected",
        "databasePool": "Healthy",
        "cacheStatus": "Active"
      }
    },
    "diskSpace": {...},
    "ping": {...}
  }
}
```

## Complete Metrics Summary

Get all metrics in one call:

```bash
curl http://localhost:8080/api/metrics/summary

# Response:
{
  "loginMetrics": {
    "successCount": 5.0,
    "failureCount": 2.0,
    "totalAttempts": 7.0
  },
  "gaugeMetrics": {
    "activeUsers": 3,
    "queueSize": 4,
    "systemLoad": 45
  },
  "actuatorEndpoints": {
    "allMetrics": "/actuator/metrics",
    "loginSuccess": "/actuator/metrics/counter.login.success",
    ...
  }
}
```

## Prometheus Integration

The `/actuator/prometheus` endpoint exposes metrics in Prometheus format:

```bash
curl http://localhost:8080/actuator/prometheus

# Output (partial):
# HELP counter_login_success_total Number of successful login attempts
# TYPE counter_login_success_total counter
counter_login_success_total{service="login",outcome="success"} 5.0

# HELP gauge_active_users Number of currently active users
# TYPE gauge_active_users gauge
gauge_active_users{type="users"} 3.0
```

## Browsing All Metrics

List all available metrics:

```bash
curl http://localhost:8080/actuator/metrics

# Response includes:
{
  "names": [
    "counter.login.failure",
    "counter.login.success",
    "counter.login.total",
    "gauge.active.users",
    "gauge.queue.size",
    "gauge.system.load",
    "http.server.requests",
    "jvm.memory.used",
    "cache.gets",
    ...
  ]
}
```

## Tips and Best Practices

1. **Use Tags** - Filter metrics by tags for specific dimensions
   ```bash
   curl "/actuator/metrics/counter.login.success?tag=outcome:success"
   ```

2. **Monitor Cache Performance** - Watch hit ratios
   ```bash
   # High miss ratio = cache not effective
   curl "/actuator/metrics/cache.gets?tag=result:miss"
   ```

3. **Set Alerts** - Use gauge thresholds for alerting
   - activeUsers > 1000 → scale up
   - systemLoad > 90 → investigate
   - queueSize > 100 → process backlog

4. **Secure Production** - Limit endpoint exposure
   ```properties
   management.endpoints.web.exposure.include=health,metrics,prometheus
   ```
