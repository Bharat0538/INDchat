package com.indchat.auth.service;

import com.indchat.auth.dto.LoginRequest;
import com.indchat.auth.dto.RegisterRequest;
import com.indchat.auth.dto.AuthResponse;
import com.indchat.auth.entity.User;
import com.indchat.auth.repository.UserRepository;
import com.indchat.auth.client.UserServiceClient;
import com.indchat.shared.security.JwtUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final OtpService otpService;
    private final UserServiceClient userServiceClient;

    public AuthService(UserRepository userRepository, JwtUtil jwtUtil, OtpService otpService, UserServiceClient userServiceClient) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.otpService = otpService;
        this.userServiceClient = userServiceClient;
    }

    public String sendOtp(String phoneNumber) {
        String otp = otpService.generateOtp(phoneNumber);
        // In production, integrate with SMS service like Twilio
        System.out.println("OTP for " + phoneNumber + ": " + otp);
        return otp;  // Return OTP for testing purposes
    }

    public AuthResponse register(RegisterRequest request) {
        if (!otpService.verifyOtp(request.phoneNumber(), request.otp())) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new IllegalArgumentException("User already exists");
        }

        User user = new User();
        user.setPhoneNumber(request.phoneNumber());
        user.setName(request.name());
        user.setStatus(User.UserStatus.ONLINE);

        user = userRepository.save(user);

        // AUTOMATICALLY CREATE USER IN USER-SERVICE
        userServiceClient.createUserInUserService(user.getId(), user.getPhoneNumber(), user.getName());

        String token = jwtUtil.generateToken(user.getId(), user.getPhoneNumber());

        return new AuthResponse(
            user.getId(),
            user.getPhoneNumber(),
            user.getName(),
            user.getAvatarUrl(),
            token
        );
    }

    public AuthResponse login(LoginRequest request) {
        if (!otpService.verifyOtp(request.phoneNumber(), request.otp())) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        User user = userRepository.findByPhoneNumber(request.phoneNumber())
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setLastSeen(Instant.now());
        user.setStatus(User.UserStatus.ONLINE);
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId(), user.getPhoneNumber());

        return new AuthResponse(
            user.getId(),
            user.getPhoneNumber(),
            user.getName(),
            user.getAvatarUrl(),
            token
        );
    }
}
