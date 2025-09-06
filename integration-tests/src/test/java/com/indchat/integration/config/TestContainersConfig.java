package com.indchat.integration.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@TestConfiguration
public class TestContainersConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    // Configuration for integration tests using running services
    // No TestContainers needed since services are already running
}
