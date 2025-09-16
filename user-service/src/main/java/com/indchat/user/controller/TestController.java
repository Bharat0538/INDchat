package com.indchat.user.controller;

import com.indchat.user.dto.UserProfileDto;
import com.indchat.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/test")
public class TestController {

    private final UserService userService;

    public TestController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/create-test-users")
    public ResponseEntity<String> createTestUsers() {
        try {
            // Create test users with specific UUIDs to demonstrate the fix
            UUID user1Id = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
            UUID user2Id = UUID.fromString("550e8400-e29b-41d4-a716-446655440002");
            UUID user3Id = UUID.fromString("550e8400-e29b-41d4-a716-446655440003");

            // Create users using the fixed createUserFromAuth method
            UserProfileDto user1 = userService.createUserFromAuth(user1Id, "+1234567890", "John Doe");
            UserProfileDto user2 = userService.createUserFromAuth(user2Id, "+1987654321", "Jane Smith");
            UserProfileDto user3 = userService.createUserFromAuth(user3Id, "+1555123456", "Bob Johnson");

            return ResponseEntity.ok("Successfully created test users:\n" +
                "1. " + user1.name() + " (ID: " + user1.id() + ")\n" +
                "2. " + user2.name() + " (ID: " + user2.id() + ")\n" +
                "3. " + user3.name() + " (ID: " + user3.id() + ")");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to create test users: " + e.getMessage());
        }
    }

    @GetMapping("/search-demo")
    public ResponseEntity<List<UserProfileDto>> searchDemo(@RequestParam String query) {
        List<UserProfileDto> results = userService.searchUsers(query, 10);
        return ResponseEntity.ok(results);
    }
}
