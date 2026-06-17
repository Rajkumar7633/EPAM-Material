package com.epam.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Entry point for the API Gateway microservice.
 *
 * <p>Spring Cloud Gateway centralizes all client traffic and routes it to the
 * appropriate downstream service:
 * <ul>
 *   <li>{@code /product-service/**}   → product-service  (port 8080)</li>
 *   <li>{@code /inventory-service/**} → inventory-service (port 8081)</li>
 * </ul>
 *
 * <p>{@code @EnableDiscoveryClient} registers this gateway with Eureka so that
 * {@code lb://} URIs in the route configuration are resolved via the service
 * registry — no hard-coded host:port URLs needed.
 *
 * <p>A {@link com.epam.gateway.filter.LoggingFilter} global filter logs every
 * incoming request (method, path, remote address) before forwarding it.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
