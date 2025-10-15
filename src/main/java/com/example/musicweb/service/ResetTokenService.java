package com.example.musicweb.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class ResetTokenService {
    private final StringRedisTemplate redisTemplate;

    public ResetTokenService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Lưu token kèm userId/email với TTL
    public void saveToken(String email, String token, long minutes) {
        redisTemplate.opsForValue().set("reset:" + email, token, minutes, TimeUnit.MINUTES);
    }

    // Lấy token
    public String getToken(String email) {
        return redisTemplate.opsForValue().get("reset:" + email);
    }

    // Xóa token sau khi dùng
    public void deleteToken(String email) {
        redisTemplate.delete("reset:" + email);
    }
}
