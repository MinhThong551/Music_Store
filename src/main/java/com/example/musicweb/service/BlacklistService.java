package com.example.musicweb.service;

import com.example.musicweb.common.constants.RedisKeyConstants;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Service
public class BlacklistService {

    private final RedisTemplate redisTemplate;

    public BlacklistService(RedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void addToBlacklist(Long userId, String jti, long expirationMillis) {
        String key = RedisKeyConstants.getUserBlackListKey(userId);
        Map<String, Long> value = (Map<String, Long>) redisTemplate.opsForValue().get(key);
        if (value == null) {
            value = new HashMap<>();
        }

        value.put(jti, expirationMillis);
        redisTemplate.opsForValue().set(key, value);

        long now = System.currentTimeMillis();
        long ttl = expirationMillis - now;
        if (ttl > 0) {
            redisTemplate.expire(key, Duration.ofMillis(ttl));
        }
    }//check lại các trường hợp lỗi


    /**
     * Kiểm tra xem jti của refresh token đã bị blacklist (revoke) hay chưa.
     */
    public boolean isRefreshBlacklisted(Long userId, String jti) {
        String key = RedisKeyConstants.getUserBlackListKey(userId);
        Map<String, Long> value = (Map<String, Long>) redisTemplate .opsForValue().get(key);
        if (value == null || !value.containsKey(jti)) {
            return false;
        }
        //kiểm tra jti có trong map , đá ra login , còn ko có thì cho qua , check tg hiện tới với
        long currentTime = System.currentTimeMillis();
        Iterator<Map.Entry<String, Long>> iterator = value.entrySet().iterator();
        boolean isBlacklisted = false;

        while (iterator.hasNext()) {
            Map.Entry<String, Long> entry = iterator.next();
            long expirationTime = entry.getValue();
            if (currentTime >= expirationTime) {
                iterator.remove();
            }
            if (entry.getKey().equals(jti) && currentTime < expirationTime) {
                isBlacklisted = true;
            }
        }
        redisTemplate.opsForValue().set(key, value);

        return isBlacklisted;
    }
}
