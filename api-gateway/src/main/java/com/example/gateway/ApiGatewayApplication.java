package com.example.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ApiGatewayApplication - Central Entry Point for All Microservices
 *
 * <p>This gateway acts as the single entry point for all client requests
 * in the Doctor Appointment System. It routes traffic to the appropriate
 * microservice based on path patterns, and discovers service instances
 * dynamically via Eureka.</p>
 *
 * <p>Routes defined in application.yml:
 * <ul>
 *   <li>GET /user/**        → user-service</li>
 *   <li>GET /doctor/**      → doctor-service</li>
 *   <li>GET /appointment/** → appointment-service</li>
 *   <li>GET /notification/**→ notification-service</li>
 * </ul>
 * </p>
 *
 * <p>Gateway running at: http://localhost:8080</p>
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
