package com.example.musicweb.controller;

import com.example.musicweb.common.utils.ResponseUtils;
import com.example.musicweb.dto.request.ChangePasswordRequest;
import com.example.musicweb.dto.request.LoginRequest;
import com.example.musicweb.dto.request.RegisterRequest;
import com.example.musicweb.dto.response.UserInfo;
import com.example.musicweb.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/refresh-redis")
    public ResponseEntity<?>refreshRedis(){
        return ResponseUtils.successResponse("Success",authService.removeAllWmCourseKeys());
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseUtils.successResponse("Đăng ký thành công");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        return ResponseUtils.successResponse("Đăng nhập thành công", authService.login(request));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(HttpServletRequest request) {
        return ResponseUtils.successResponse("Success", authService.refreshToken(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        authService.logout(request);
        return ResponseUtils.successResponse("Đăng xuất thành công");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");

        boolean result = authService.forgotPassword(email);
        if (result) {
            return ResponseUtils.successResponse("Mail reset password đã được gửi tới " + email);
        }
        return ResponseUtils.errorResponse("Email không tồn tại trong hệ thống");
    }
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String newPassword = body.get("newPassword");
        String token = body.get("token");
        boolean result = authService.resetPassword(email, token, newPassword);
        if (result) {
            return ResponseUtils.successResponse("Mật khẩu đã được đổi thành công");
        }
        return ResponseUtils.errorResponse("Token không hợp lệ hoặc đã hết hạn");
    }

    @PostMapping("/info")
    public ResponseEntity<?> getUserInfo(HttpServletRequest request) {
        return ResponseUtils.successResponse("Success",authService.getUserInfo(request));
    }
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(HttpServletRequest request, @Valid @RequestBody ChangePasswordRequest req) {
        authService.changePassword(request, req.getOldPassword(), req.getNewPassword());
        return ResponseUtils.successResponse("Đổi mật khẩu thành công", null);
    }
}
