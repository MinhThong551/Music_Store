package com.example.musicweb.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionRequest {
    @NotNull(message = "Tên không hợp lệ")
    @NotBlank(message = "Tên không hợp lệ")
    private String name;
    @NotNull(message = "Số điện thoại không hợp lệ")
    @NotBlank(message = "Số điện thoại không hợp lệ")
    private String phone;
    @NotNull(message = "Email không hợp lệ")
    @NotBlank(message = "Email không hợp lệ")
    private String email;
    @NotNull(message = "Gói không hợp lệ")
    private Long subscriptionPlanId;
    @Min(value = 1, message = "Số lượng phải >= 1")
    private int quantity;
}
