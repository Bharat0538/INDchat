package com.indchat.auth.controller;

import com.indchat.auth.dto.AuthResponse;
import com.indchat.auth.dto.LoginRequest;
import com.indchat.auth.dto.RegisterRequest;
import com.indchat.auth.dto.SendOtpRequest;
import com.indchat.auth.dto.SendOtpResponse;
import com.indchat.auth.dto.UserProfileResponse;
import com.indchat.auth.service.AuthService;
import com.indchat.auth.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/send-otp")
    public ResponseEntity<SendOtpResponse> sendOtp(@RequestBody @Valid SendOtpRequest request) {
        String otp = authService.sendOtp(request.phoneNumber());
        SendOtpResponse response = new SendOtpResponse(
            "OTP sent successfully",
            otp  // Including OTP in response for testing purposes
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody @Valid RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getCurrentUser(@RequestHeader("Authorization") String token) {
        UserProfileResponse response = userService.getCurrentUser(token);
        return ResponseEntity.ok(response);
    }
}
