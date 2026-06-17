package com.epam.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Global logging filter for the API Gateway.
 *
 * <p>Runs before every routed request and logs:
 * <ul>
 *   <li>HTTP method (GET, POST, …)</li>
 *   <li>Request path</li>
 *   <li>Remote address of the caller</li>
 * </ul>
 *
 * <p>Implements {@link GlobalFilter} so it applies to all routes automatically —
 * no per-route configuration needed.
 *
 * <p>Implements {@link Ordered} with {@code HIGHEST_PRECEDENCE} to ensure this
 * filter runs first in the filter chain, before any route-specific filters.
 */
@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);

    /**
     * Logs the incoming request details and then delegates to the next filter
     * in the chain (i.e. the actual routing).
     *
     * @param exchange the current server exchange (request + response)
     * @param chain    the remaining filter chain
     * @return a {@link Mono} that completes when the downstream response is sent
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        logger.info("Incoming request — method={}, path={}, remoteAddress={}",
                request.getMethod(),
                request.getURI().getPath(),
                request.getRemoteAddress());

        return chain.filter(exchange);
    }

    /**
     * Returns the highest precedence so this filter executes first.
     */
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
