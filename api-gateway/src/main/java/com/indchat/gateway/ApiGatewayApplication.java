package com.indchat.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("auth-service", r -> r.path("/api/v1/auth/**")
                .uri("http://auth-service:8081"))
            .route("message-service", r -> r.path("/api/v1/messages/**")
                .uri("http://message-service:8082"))
            .route("group-service", r -> r.path("/api/v1/groups/**")
                .uri("http://group-service:8083"))
            .route("presence-service", r -> r.path("/api/v1/presence/**")
                .uri("http://presence-service:8084"))
            .route("media-service", r -> r.path("/api/v1/media/**")
                .uri("http://media-service:8085"))
            .route("websocket", r -> r.path("/ws-chat/**")
                .uri("http://message-service:8082"))
            .build();
    }
}
