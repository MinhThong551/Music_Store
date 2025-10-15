package com.example.musicweb.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;

import static com.example.musicweb.common.utils.HashUtils.*;

@Data
@NoArgsConstructor
public class PaymentAccountResponse {
    private String paymentKey;
    private String paymentName = BANK_NAME;
    private String logo = "";
    private String accountNumber = BANK_ACCOUNT_NUMBER;
    private String accountName = BANK_ACCOUNT_NAME;
    private String qRCode;

    public PaymentAccountResponse(String paymentKey, String qRCode) {
        this.paymentKey = paymentKey;
        this.qRCode = qRCode;
    }
}
