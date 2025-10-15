package com.example.musicweb.dto.response;

import com.example.musicweb.entity.Transaction;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class TransactionResponse {
    private String transKey;
    private String userName;
    private String phone;
    private String email;
    private String subscriptionPlanName;
    private String status;
    private BigDecimal amount;
    private int quantity;
    private int fee;
    private BigDecimal totalAmount;
    private Long createdAt;
    private Long updatedAt;
    private PaymentAccountResponse paymentInfo;

    public TransactionResponse(Transaction transaction, String qRCode) {
        this.transKey = transaction.getTransKey();
        this.userName = transaction.getUserName();
        this.phone = transaction.getPhone();
        this.email = transaction.getEmail();
        this.subscriptionPlanName = transaction.getSubscriptionPlanName();
        this.status = transaction.getStatus().getMsg();
        this.amount = transaction.getAmount();
        this.quantity = transaction.getQuantity();
        this.fee = transaction.getFee();
        this.totalAmount = transaction.getTotalAmount();
        this.createdAt = transaction.getCreatedAt();
        this.updatedAt = transaction.getUpdatedAt();
        this.paymentInfo = new PaymentAccountResponse(transaction.getTransKey(), qRCode);
    }

    public TransactionResponse(Transaction transaction) {
        this.transKey = transaction.getTransKey();
        this.userName = transaction.getUserName();
        this.phone = transaction.getPhone();
        this.email = transaction.getEmail();
        this.subscriptionPlanName = transaction.getSubscriptionPlanName();
        this.status = transaction.getStatus().getMsg();
        this.amount = transaction.getAmount();
        this.quantity = transaction.getQuantity();
        this.fee = transaction.getFee();
        this.totalAmount = transaction.getTotalAmount();
        this.createdAt = transaction.getCreatedAt();
        this.updatedAt = transaction.getUpdatedAt();
        this.paymentInfo = null;
    }

}
