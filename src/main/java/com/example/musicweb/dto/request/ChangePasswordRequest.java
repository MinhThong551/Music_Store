package com.example.musicweb.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangePasswordRequest {
    @NotBlank(message = "Mật khẩu không được để trống")
    private String oldPassword;

    @NotBlank(message = "Mật khẩu không được để trống")
    private String newPassword;
}
