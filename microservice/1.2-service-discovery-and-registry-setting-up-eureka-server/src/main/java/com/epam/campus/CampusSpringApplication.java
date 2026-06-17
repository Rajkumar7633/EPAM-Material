package com.epam.campus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Entry point for the ProductService microservice.
 * {@code @EnableDiscoveryClient} activates Eureka client registration,
 * allowing this service to be discovered dynamically via the Eureka registry.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class CampusSpringApplication {

	public static void main(String[] args) {
		SpringApplication.run(CampusSpringApplication.class, args);
	}

}
