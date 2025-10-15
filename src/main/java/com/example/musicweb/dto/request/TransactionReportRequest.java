package com.example.musicweb.dto.request;

import com.example.musicweb.enums.TransactionStatus;
import com.example.musicweb.enums.TransactionStatusDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TransactionReportRequest {

    @Size(max = 255, message = "Từ khóa không được dài quá 255 ký tự")
    private String keyword;

    @JsonDeserialize(using = TransactionStatusDeserializer.class)
    private TransactionStatus status;

    @NotNull(message = "Ngày bắt đầu là bắt buộc")
    @Min(value = 0, message = "Ngày bắt đầu không hợp lệ")
    private Long startDate;

    @NotNull(message = "Ngày kết thúc là bắt buộc")
    @Min(value = 0, message = "Ngày kết thúc không hợp lệ")
    private Long endDate;
}