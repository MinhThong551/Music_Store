package com.example.musicweb.enums;

import com.example.musicweb.exception.AppException;
import com.example.musicweb.exception.ErrorCode;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;


public class TransactionStatusDeserializer extends JsonDeserializer<TransactionStatus> {
    @Override
    public TransactionStatus deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return TransactionStatus.valueOf(value.toUpperCase());
        } catch (Exception e) {
            throw new AppException(ErrorCode.CUSTOM_ERROR, "Trạng thái giao dịch không hợp lệ");
        }
    }
}