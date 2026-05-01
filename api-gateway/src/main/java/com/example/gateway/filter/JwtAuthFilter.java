package com.example.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * JwtAuthFilter — reactive gateway filter that:
 *  1. Skips public endpoints (login, register)
 *  2. Extracts Bearer token from Authorization header
 *  3. Validates JWT signature and expiry
 *  4. Forwards username as X-User-Email header to downstream services
 *  5. Returns 401 Unauthorized if token is missing or invalid
 */
@Component
@Slf4j
public class JwtAuthFilter extends AbstractGatewayFilterFactory<JwtAuthFilter.Config> {

    // Endpoints that do NOT require a JWT token
    private static final List<String> PUBLIC_PATHS = List.of(
            "/user/api/auth/register",
            "/user/api/auth/login",
            "/user/api/auth/health",
            "/actuator"
    );

    @Autowired
    private JwtUtil jwtUtil;

    public JwtAuthFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();

            // Always allow CORS preflight through without JWT checks
            if (HttpMethod.OPTIONS.equals(request.getMethod())) {
                return chain.filter(exchange);
            }

            // Skip JWT check for public paths
            if (isPublicPath(path)) {
                log.debug("Public path — skipping JWT check: {}", path);
                return chain.filter(exchange);
            }

            // Require Authorization header
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                log.warn("Missing Authorization header for path: {}", path);
                return onError(exchange, "Missing Authorization header", HttpStatus.UNAUTHORIZED);
            }

            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return onError(exchange, "Authorization header must start with 'Bearer '", HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.substring(7);

            if (!jwtUtil.isTokenValid(token)) {
                log.warn("Invalid or expired JWT token for path: {}", path);
                return onError(exchange, "Invalid or expired JWT token", HttpStatus.UNAUTHORIZED);
            }

            // Append the authenticated user's email as a header for downstream services
            String username = jwtUtil.extractUsername(token);
            log.debug("JWT valid for user: {} — routing to: {}", username, path);

            ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                    .header("X-User-Email", username)
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        };
    }

    /**
     * Returns true for any endpoint that must bypass JWT validation.
     * Uses contains("/api/auth/") so trailing slashes and future sub-paths
     * are handled automatically without touching this method.
     */
    private boolean isPublicPath(String path) {
        if (path == null) return false;
        // Normalize: strip trailing slash
        String p = path.endsWith("/") && path.length() > 1
                ? path.substring(0, path.length() - 1)
                : path;
        return p.contains("/api/auth")
                || p.startsWith("/actuator")
                || PUBLIC_PATHS.stream().anyMatch(p::startsWith);
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add("Content-Type", "application/json");
        byte[] bytes = ("{\"error\":\"" + message + "\",\"status\":" + status.value() + "}").getBytes();
        var buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    public static class Config {
        // Configuration properties can be added here if needed
    }
}
