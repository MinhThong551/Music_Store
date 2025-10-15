package com.example.musicweb.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class LoginRequest {
    @NotBlank(message = "Tài khoản không đươc để trống")
    @NotNull(message = "Tài khoản không đươc để trống")
    private String username;

    @NotBlank(message = "Mật khẩu không đươc để trống")
    @NotNull(message = "Mật khẩu không đươc để trống")
    private String password;
}