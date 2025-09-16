package com.indchat.presence;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.indchat.presence", "com.indchat.shared"})
public class PresenceServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PresenceServiceApplication.class, args);
    }
}
