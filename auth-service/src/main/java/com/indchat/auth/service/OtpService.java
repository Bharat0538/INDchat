package com.indchat.auth.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Random;

@Service
public class OtpService {

    private final RedisTemplate<String, String> redisTemplate;
    private final Random random = new Random();

    public OtpService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String generateOtp(String phoneNumber) {
        String otp = String.format("%06d", random.nextInt(1000000));
        String key = "otp:" + phoneNumber;

        redisTemplate.opsForValue().set(key, otp, Duration.ofMinutes(5));

        return otp;
    }

    public boolean verifyOtp(String phoneNumber, String otp) {
        String key = "otp:" + phoneNumber;
        String storedOtp = redisTemplate.opsForValue().get(key);

        if (storedOtp != null && storedOtp.equals(otp)) {
            redisTemplate.delete(key);
            return true;
        }

        return false;
    }
}
