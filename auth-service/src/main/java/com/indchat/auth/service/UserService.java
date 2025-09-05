package com.indchat.auth.service;

import com.indchat.auth.dto.UserProfileResponse;
import com.indchat.auth.entity.User;
import com.indchat.auth.repository.UserRepository;
import com.indchat.shared.security.JwtUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    public UserProfileResponse getCurrentUser(String token) {
        // Remove "Bearer " prefix if present
        String actualToken = token.startsWith("Bearer ") ? token.substring(7) : token;

        UUID userId = jwtUtil.getUserIdFromToken(actualToken);
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return new UserProfileResponse(
            user.getId(),
            user.getPhoneNumber(),
            user.getName(),
            user.getAvatarUrl(),
            user.getLastSeen(),
            user.getStatus().name()
        );
    }
}
