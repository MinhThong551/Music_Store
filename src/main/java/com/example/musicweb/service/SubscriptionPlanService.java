package com.example.musicweb.service;

import com.example.musicweb.dto.SubscriptionPlanDTO;
import com.example.musicweb.entity.SubscriptionPlan;
import com.example.musicweb.exception.AppException;
import com.example.musicweb.exception.ErrorCode;
import com.example.musicweb.repository.SubscriptionPlanRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.example.musicweb.common.constants.RedisKeyConstants.getSubscriptionPlanKey;
import static com.example.musicweb.common.constants.RedisKeyConstants.getSubscriptionPlansMapKey;

@Service
@RequiredArgsConstructor
public class SubscriptionPlanService {

    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final RedisTemplate<String,Object> redisTemplate;
    private final ObjectMapper objectMapper;

    public SubscriptionPlan findById(Long id) {
        System.out.println("Find Subscription Plan By ID: " + id);
        String key = getSubscriptionPlanKey(id);

        SubscriptionPlan cachedPlan = getFromCache(key);
        if (cachedPlan != null) {
            return cachedPlan;
        }

        SubscriptionPlan plan = subscriptionPlanRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.DATA_NOTFOUND,"Không tìm thấy gói dịch vụ"));

        // 3. Cập nhật lại cache
        putToCache(key, plan);

        return plan;
    }

    private SubscriptionPlan getFromCache(String key) {
        try {
            Object cached = redisTemplate.opsForValue().get(key);
            if (cached == null) return null;

            if (cached instanceof String json) {
                return objectMapper.readValue(json, SubscriptionPlan.class);
            }
            if (cached instanceof SubscriptionPlan plan) {
                return plan;
            }
        } catch (Exception e) {
            // log ở mức warning thôi, để fallback DB
            System.err.println("[Redis] Lỗi khi đọc key " + key + ": " + e.getMessage());
        }
        return null;
    }

    private void putToCache(String key, SubscriptionPlan plan) {
        try {
            String json = objectMapper.writeValueAsString(plan);
            redisTemplate.opsForValue().set(key, json);
        } catch (Exception e) {
            System.err.println("[Redis] Lỗi khi ghi key " + key + ": " + e.getMessage());
        }
    }

    public List<SubscriptionPlanDTO> getAllPlans() {
        String redisKey = getSubscriptionPlansMapKey();

        Map<Long, SubscriptionPlanDTO> planMap =
                (Map<Long, SubscriptionPlanDTO>) redisTemplate.opsForValue().get(redisKey);

        if (planMap != null) {
            return new ArrayList<>(planMap.values());
        }

        // Redis chưa có -> load từ DB
        List<SubscriptionPlanDTO> plans = subscriptionPlanRepository.findAll()
                .stream()
                .map(SubscriptionPlanDTO::fromEntity)
                .toList();

        if (!plans.isEmpty()) {
            Map<Long, SubscriptionPlanDTO> newMap = plans.stream()
                    .collect(Collectors.toMap(SubscriptionPlanDTO::getId, Function.identity()));
            redisTemplate.opsForValue().set(redisKey, newMap, 30, TimeUnit.DAYS);
        }

        return plans;
    }

    public List<SubscriptionPlanDTO> getAllActivePlans() {
        return getAllPlans().stream()
                .filter(SubscriptionPlanDTO::isActive)
                .toList();
    }

    public void updatePlanCache(SubscriptionPlanDTO plan) {
        String redisKey = getSubscriptionPlansMapKey();

        Map<Long, SubscriptionPlanDTO> planMap =
                (Map<Long, SubscriptionPlanDTO>) redisTemplate.opsForValue().get(redisKey);

        if (planMap == null) {
            // Redis chưa có -> load từ DB
            planMap = subscriptionPlanRepository.findAll()
                    .stream()
                    .map(SubscriptionPlanDTO::fromEntity)
                    .collect(Collectors.toMap(SubscriptionPlanDTO::getId, Function.identity()));
        }

        planMap.put(plan.getId(), plan);

        redisTemplate.opsForValue().set(redisKey, planMap, 30, TimeUnit.DAYS);
    }


    public void deletePlanCache(Long planId) {
        String redisKey = getSubscriptionPlansMapKey();

        Map<Long, SubscriptionPlanDTO> planMap =
                (Map<Long, SubscriptionPlanDTO>) redisTemplate.opsForValue().get(redisKey);

        if (planMap != null) {
            planMap.remove(planId);

            if (planMap.isEmpty()) {
                redisTemplate.delete(redisKey);
            } else {
                redisTemplate.opsForValue().set(redisKey, planMap, 30, TimeUnit.DAYS);
            }
        }
    }


}
