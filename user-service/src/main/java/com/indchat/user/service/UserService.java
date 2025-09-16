package com.indchat.user.service;

import com.indchat.user.dto.UserProfileDto;
import com.indchat.user.dto.UpdateUserProfileDto;
import com.indchat.user.entity.User;
import com.indchat.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserProfileDto getUserProfile(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        return mapToDto(user);
    }

    public UserProfileDto getUserByPhoneNumber(String phoneNumber) {
        User user = userRepository.findByPhoneNumber(phoneNumber)
            .orElseThrow(() -> new RuntimeException("User not found with phone number: " + phoneNumber));
        return mapToDto(user);
    }

    public UserProfileDto updateUserProfile(UUID userId, UpdateUserProfileDto updateDto) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        if (updateDto.name() != null) {
            user.setName(updateDto.name());
        }
        if (updateDto.avatarUrl() != null) {
            user.setAvatarUrl(updateDto.avatarUrl());
        }
        if (updateDto.bio() != null) {
            user.setBio(updateDto.bio());
        }
        if (updateDto.status() != null) {
            try {
                user.setStatus(User.UserStatus.valueOf(updateDto.status().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid status: " + updateDto.status());
            }
        }

        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> searchUsers(String query, int limit) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        String trimmedQuery = query.trim();
        List<User> users = userRepository.searchUsers(trimmedQuery);

        // Log for debugging
        System.out.println("Search query: '" + trimmedQuery + "', found " + users.size() + " users");

        return users.stream()
            .limit(limit)
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    public void blockUser(UUID currentUserId, UUID targetUserId) {
        // TODO: Implement user blocking logic
        // This would typically involve a separate BlockedUser entity
        throw new RuntimeException("Block user functionality not yet implemented");
    }

    public void unblockUser(UUID currentUserId, UUID targetUserId) {
        // TODO: Implement user unblocking logic
        throw new RuntimeException("Unblock user functionality not yet implemented");
    }

    @Transactional(readOnly = true)
    public List<UserProfileDto> getBlockedUsers(UUID userId) {
        // TODO: Implement get blocked users logic
        throw new RuntimeException("Get blocked users functionality not yet implemented");
    }

    public UserProfileDto createUser(String phoneNumber, String name) {
        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new RuntimeException("User already exists with phone number: " + phoneNumber);
        }

        User user = new User(phoneNumber, name);
        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    public UserProfileDto createUserFromAuth(UUID userId, String phoneNumber, String name) {
        // Check if user already exists
        Optional<User> existingUser = userRepository.findById(userId);
        if (existingUser.isPresent()) {
            return mapToDto(existingUser.get());
        }

        // Check if user exists by phone number
        Optional<User> existingByPhone = userRepository.findByPhoneNumber(phoneNumber);
        if (existingByPhone.isPresent()) {
            return mapToDto(existingByPhone.get());
        }

        User user = new User(userId, phoneNumber, name); // Use the new constructor with UUID
        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    // Add method to get all users for debugging
    @Transactional(readOnly = true)
    public List<UserProfileDto> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    public void updateLastSeen(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        user.setLastSeen(Instant.now());
        user.setStatus(User.UserStatus.ONLINE);
        userRepository.save(user);
    }

    private UserProfileDto mapToDto(User user) {
        return new UserProfileDto(
            user.getId(),
            user.getPhoneNumber(),
            user.getName(),
            user.getAvatarUrl(),
            user.getBio(),
            user.getLastSeen(),
            user.getStatus() != null ? user.getStatus().name() : null,
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
}