package com.epam.inventory.client;

import com.epam.inventory.dto.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Feign Client for communicating with the ProductService microservice.
 *
 * <p>Spring Cloud OpenFeign generates a runtime proxy for this interface.
 * The {@code name} attribute matches the {@code spring.application.name} of
 * ProductService ({@code "product-service"}), so Eureka resolves the actual
 * host/port at runtime — no hard-coded URLs needed.
 *
 * <p>The {@code fallbackFactory} wires in {@link ProductFeignClientFallbackFactory},
 * which is invoked by the Resilience4j circuit breaker whenever a call fails.
 * It translates 404 responses into {@code ProductNotFoundException} and any
 * other failure into {@code ProductServiceUnavailableException}.
 *
 * <p>Usage: inject {@code ProductFeignClient} anywhere in the InventoryService
 * and call its methods as if they were local Java methods.
 */
@FeignClient(name = "product-service", fallbackFactory = ProductFeignClientFallbackFactory.class)
public interface ProductFeignClient {

    /**
     * Fetches all products from ProductService.
     *
     * @return list of all products
     */
    @GetMapping("/products")
    List<ProductResponse> getAllProducts();

    /**
     * Fetches a single product by its ID from ProductService.
     *
     * @param id the product ID
     * @return the matching product
     */
    @GetMapping("/products/{id}")
    ProductResponse getProductById(@PathVariable("id") Long id);
}
