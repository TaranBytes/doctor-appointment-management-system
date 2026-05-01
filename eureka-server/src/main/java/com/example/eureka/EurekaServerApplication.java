package com.example.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * EurekaServerApplication - Service Discovery Server
 *
 * <p>This is the central registry for all microservices in the
 * Doctor Appointment System. All services register themselves here,
 * and clients discover service locations through this server.</p>
 *
 * <p>Dashboard available at: http://localhost:8761</p>
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
