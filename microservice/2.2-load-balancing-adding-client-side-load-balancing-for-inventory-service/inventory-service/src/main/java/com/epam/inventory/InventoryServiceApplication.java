package com.epam.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Entry point for the InventoryService microservice.
 *
 * <p>{@code @EnableDiscoveryClient} registers this service with the Eureka registry
 * so other services can discover it by name.
 *
 * <p>{@code @EnableFeignClients} activates all interfaces annotated with
 * {@code @FeignClient} in this package, enabling declarative HTTP calls to
 * other registered microservices (e.g. product-service).
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }
}
