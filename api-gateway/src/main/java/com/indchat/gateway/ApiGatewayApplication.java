package com.indchat.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    // Removed Java-based route configuration to avoid conflicts with YAML configuration
    // All routes are now defined in application.yml for better maintainability
}
