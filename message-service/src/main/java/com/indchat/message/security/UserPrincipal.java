package com.indchat.message.security;

import java.util.UUID;

public class UserPrincipal {
    private final UUID userId;
    private final String phoneNumber;

    public UserPrincipal(UUID userId, String phoneNumber) {
        this.userId = userId;
        this.phoneNumber = phoneNumber;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    @Override
    public String toString() {
        return "UserPrincipal{" +
                "userId=" + userId +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}
