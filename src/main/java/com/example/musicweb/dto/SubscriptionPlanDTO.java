package com.example.musicweb.dto;

import com.example.musicweb.entity.SubscriptionPlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPlanDTO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private int expirationDay;
    private boolean active;
    private Long createdAt;

    public static SubscriptionPlanDTO fromEntity(SubscriptionPlan subscriptionPlan) {
        return SubscriptionPlanDTO.builder()
                .id(subscriptionPlan.getId())
                .name(subscriptionPlan.getName())
                .description(subscriptionPlan.getDescription())
                .price(subscriptionPlan.getPrice())
                .expirationDay(subscriptionPlan.getExpirationDay())
                .active(subscriptionPlan.isActive())
                .createdAt(subscriptionPlan.getCreatedAt())
                .build();
    }
}

