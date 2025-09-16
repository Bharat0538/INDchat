package com.indchat.auth.client;

import com.indchat.auth.dto.CreateUserFromAuthRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Component
public class UserServiceClient {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceClient.class);

    private final RestTemplate restTemplate;
    private final String userServiceUrl;

    public UserServiceClient(RestTemplate restTemplate,
                           @Value("${user-service.url:http://localhost:8082}") String userServiceUrl) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
    }

    public void createUserInUserService(UUID userId, String phoneNumber, String name) {
        try {
            CreateUserFromAuthRequest request = new CreateUserFromAuthRequest(userId, phoneNumber, name);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("X-Service-Communication", "auth-service"); // Internal service header

            HttpEntity<CreateUserFromAuthRequest> entity = new HttpEntity<>(request, headers);

            String url = userServiceUrl + "/api/v1/users/internal/create-from-auth"; // Use internal endpoint

            ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                String.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Successfully created user {} in user-service", userId);
            } else {
                logger.error("Failed to create user {} in user-service. Status: {}",
                           userId, response.getStatusCode());
            }

        } catch (Exception e) {
            logger.error("Error creating user {} in user-service: {}", userId, e.getMessage(), e);
            // Don't throw exception to avoid breaking the registration flow
            // In production, you might want to implement retry logic or dead letter queue
        }
    }
}
