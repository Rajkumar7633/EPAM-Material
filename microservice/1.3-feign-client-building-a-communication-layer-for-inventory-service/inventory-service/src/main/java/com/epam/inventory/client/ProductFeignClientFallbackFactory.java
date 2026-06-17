package com.epam.inventory.client;

import com.epam.inventory.dto.ProductResponse;
import com.epam.inventory.exception.ProductNotFoundException;
import com.epam.inventory.exception.ProductServiceUnavailableException;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Fallback factory for {@link ProductFeignClient}.
 *
 * <p>Invoked by the Resilience4j circuit breaker whenever a Feign call to
 * ProductService fails — either because the circuit is open or because the
 * call threw an exception. The {@code cause} parameter carries the original
 * exception so that 404 (product not found) can be distinguished from 5xx /
 * connection failures (service unavailable).
 *
 * <p>Registered via {@code @FeignClient(fallbackFactory = ...)} and activated
 * only when {@code spring.cloud.openfeign.circuitbreaker.enabled=true}.
 */
@Component
public class ProductFeignClientFallbackFactory implements FallbackFactory<ProductFeignClient> {

    private static final Logger logger = LoggerFactory.getLogger(ProductFeignClientFallbackFactory.class);

    @Override
    public ProductFeignClient create(Throwable cause) {
        return new ProductFeignClient() {

            @Override
            public List<ProductResponse> getAllProducts() {
                logger.error("Fallback triggered for getAllProducts — ProductService unavailable: {}", cause.getMessage());
                throw new ProductServiceUnavailableException(
                        "ProductService is currently unavailable. Please try again later.", cause);
            }

            @Override
            public ProductResponse getProductById(Long id) {
                // Distinguish between a genuine 404 (product does not exist)
                // and a connectivity failure (service is down / circuit open).
                if (cause instanceof FeignException feignEx && feignEx.status() == 404) {
                    logger.warn("Fallback: product with id={} not found in ProductService", id);
                    throw new ProductNotFoundException("Product not found with id: " + id);
                }
                logger.error("Fallback triggered for getProductById({}) — ProductService unavailable: {}", id, cause.getMessage());
                throw new ProductServiceUnavailableException(
                        "ProductService is currently unavailable. Please try again later.", cause);
            }
        };
    }
}
