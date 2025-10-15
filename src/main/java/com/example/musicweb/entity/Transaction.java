package com.example.musicweb.entity;

import com.example.musicweb.common.utils.HashUtils;
import com.example.musicweb.enums.TransactionStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(
        name = "`Transactions`",
        indexes = {
                @Index(name = "idx_user_id", columnList = "user_id"),
                @Index(name = "idx_subscription_plan_id", columnList = "subscription_plan_id"),
                @Index(name = "idx_status", columnList = "status"),
                @Index(name = "idx_created_at", columnList = "created_at")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trans_key", nullable = false, unique = true)
    private String transKey;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "user_name")
    private String userName;

    private String phone;
    private String email;

    @Column(name = "subscription_plan_id", nullable = false)
    private Long subscriptionPlanId;

    @Column(name = "subscription_plan_name")
    private String subscriptionPlanName;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    private BigDecimal amount;
    private int fee = 0;
    private int quantity;
    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    @Column(name = "created_at")
    private Long createdAt;

    @Column(name = "updated_at")
    private Long updatedAt;


    @PrePersist
    public void prePersist() {
        if (this.transKey == null) {
            this.transKey = HashUtils.generateTransKey("TCO");
        }
        if (this.createdAt == null) {
            this.createdAt = System.currentTimeMillis();
        }
        if (this.status == null) {
            this.status = TransactionStatus.INIT;
        }
    }

}
