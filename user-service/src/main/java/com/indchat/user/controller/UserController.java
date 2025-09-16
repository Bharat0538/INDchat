package com.indchat.user.controller;

import com.indchat.user.dto.UserProfileDto;
import com.indchat.user.dto.UpdateUserProfileDto;
import com.indchat.user.dto.ContactDto;
import com.indchat.user.dto.AddContactRequest;
import com.indchat.user.dto.CreateUserFromAuthRequest;
import com.indchat.user.security.UserPrincipal;
import com.indchat.user.service.UserService;
import com.indchat.user.service.ContactService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;
    private final ContactService contactService;

    public UserController(UserService userService, ContactService contactService) {
        this.userService = userService;
        this.contactService = contactService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("User service is healthy");
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> getCurrentUser(Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UserProfileDto userProfile = userService.getUserProfile(user.getUserId());
        return ResponseEntity.ok(userProfile);
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileDto> updateCurrentUser(
            @Valid @RequestBody UpdateUserProfileDto updateDto,
            Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UserProfileDto updatedProfile = userService.updateUserProfile(user.getUserId(), updateDto);
        return ResponseEntity.ok(updatedProfile);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserProfileDto> getUserById(@PathVariable String userId) {
        UUID userUuid = UUID.fromString(userId);
        UserProfileDto userProfile = userService.getUserProfile(userUuid);
        return ResponseEntity.ok(userProfile);
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserProfileDto>> searchUsers(
            @RequestParam("query") String query,
            @RequestParam(value = "limit", defaultValue = "20") int limit) {
        List<UserProfileDto> users = userService.searchUsers(query, limit);
        return ResponseEntity.ok(users);
    }

    // Add debugging endpoint to get all users
    @GetMapping("/all")
    public ResponseEntity<List<UserProfileDto>> getAllUsers() {
        List<UserProfileDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    // Add endpoint to create user from auth service
    @PostMapping("/create-from-auth")
    public ResponseEntity<UserProfileDto> createUserFromAuth(
            @RequestBody CreateUserFromAuthRequest request,
            Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UserProfileDto newUser = userService.createUserFromAuth(
            request.userId(),
            request.phoneNumber(),
            request.name()
        );
        return ResponseEntity.ok(newUser);
    }

    // Internal endpoint for auth-service to create users (no authentication required)
    @PostMapping("/internal/create-from-auth")
    public ResponseEntity<UserProfileDto> createUserFromAuthInternal(
            @RequestBody CreateUserFromAuthRequest request,
            @RequestHeader(value = "X-Service-Communication", required = false) String serviceHeader) {

        // Basic validation for internal service communication
        if (!"auth-service".equals(serviceHeader)) {
            return ResponseEntity.status(403).build();
        }

        UserProfileDto newUser = userService.createUserFromAuth(
            request.userId(),
            request.phoneNumber(),
            request.name()
        );
        return ResponseEntity.ok(newUser);
    }

    @GetMapping("/phone/{phoneNumber}")
    public ResponseEntity<UserProfileDto> getUserByPhoneNumber(@PathVariable String phoneNumber) {
        UserProfileDto userProfile = userService.getUserByPhoneNumber(phoneNumber);
        return ResponseEntity.ok(userProfile);
    }

    @PostMapping("/{userId}/block")
    public ResponseEntity<Void> blockUser(
            @PathVariable String userId,
            Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UUID userIdUuid = UUID.fromString(userId);
        userService.blockUser(user.getUserId(), userIdUuid);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{userId}/block")
    public ResponseEntity<Void> unblockUser(
            @PathVariable String userId,
            Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UUID userIdUuid = UUID.fromString(userId);
        userService.unblockUser(user.getUserId(), userIdUuid);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/blocked")
    public ResponseEntity<List<UserProfileDto>> getBlockedUsers(Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        List<UserProfileDto> blockedUsers = userService.getBlockedUsers(user.getUserId());
        return ResponseEntity.ok(blockedUsers);
    }

    @PostMapping("/contacts")
    public ResponseEntity<ContactDto> addContact(
            @Valid @RequestBody AddContactRequest addContactRequest,
            Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        ContactDto newContact = contactService.addContact(user.getUserId(), addContactRequest);
        return ResponseEntity.ok(newContact);
    }

    @GetMapping("/contacts")
    public ResponseEntity<List<ContactDto>> getContacts(Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        List<ContactDto> contacts = contactService.getUserContacts(user.getUserId());
        return ResponseEntity.ok(contacts);
    }

    @DeleteMapping("/contacts/{contactUserId}")
    public ResponseEntity<Void> removeContact(
            @PathVariable String contactUserId,
            Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UUID contactUserIdUuid = UUID.fromString(contactUserId);
        contactService.removeContact(user.getUserId(), contactUserIdUuid);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/contacts/{contactUserId}")
    public ResponseEntity<ContactDto> updateContactName(
            @PathVariable String contactUserId,
            @RequestParam String contactName,
            Authentication authentication) {
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        UUID contactUserIdUuid = UUID.fromString(contactUserId);
        ContactDto updatedContact = contactService.updateContactName(user.getUserId(), contactUserIdUuid, contactName);
        return ResponseEntity.ok(updatedContact);
    }
}
