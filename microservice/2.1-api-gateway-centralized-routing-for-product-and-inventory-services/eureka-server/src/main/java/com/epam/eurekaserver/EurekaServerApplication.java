package com.epam.eurekaserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka Service Registry — the central hub that all microservices register with.
 *
 * <p>When this application starts, it exposes a Eureka dashboard at
 * {@code http://localhost:8761} where you can see all registered services.
 *
 * <p>Other microservices (e.g. product-service, inventory-service, api-gateway) connect to this
 * server via {@code eureka.client.service-url.defaultZone=http://localhost:8761/eureka/}
 * and register themselves for dynamic discovery.
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
