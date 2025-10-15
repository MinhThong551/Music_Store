package com.example.musicweb.service;

import com.example.musicweb.dto.request.LoginRequest;
import com.example.musicweb.dto.request.RegisterRequest;
import com.example.musicweb.dto.response.NotificationDTO;
import com.example.musicweb.dto.response.UserInfo;
import com.example.musicweb.entity.User;
import com.example.musicweb.enums.Provider;
import com.example.musicweb.enums.Role;
import com.example.musicweb.exception.AppException;
import com.example.musicweb.exception.ErrorCode;
import com.example.musicweb.repository.NotificationRepository;
import com.example.musicweb.repository.UserRepository;
import com.example.musicweb.security.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.example.musicweb.common.utils.HashUtils.isNullOrEmpty;
import static com.example.musicweb.common.utils.HashUtils.resolveToken;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final MailService mailService;
    private final BlacklistService blacklistService;
    private final ResetTokenService resetTokenService;
    private final NotificationRepository notificationRepository;
    private final RedisTemplate<String,Object> redisTemplate;

    public List<String> removeAllWmCourseKeys() {
        String prefix = "WM_COURSE";
        List<String> deletedKeys = new ArrayList<>();

        // Lấy tất cả key bắt đầu với prefix
        Set<String> keys = redisTemplate.keys(prefix + "*");
        if (keys != null && !keys.isEmpty()) {
            deletedKeys.addAll(keys);      // lưu danh sách key đã xóa
            redisTemplate.delete(keys);    // xóa khỏi Redis
        }

        return deletedKeys;
    }


    // =============== Đăng ký ====================
    public void register(RegisterRequest request) {
        log.info("[REGISTER_USER] Bắt đầu đăng ký | username={} | email={}", request.getUsername(), request.getEmail());

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            log.warn("[REGISTER_USER] Tên đăng nhập '{}' đã tồn tại", request.getUsername());
            throw new AppException(ErrorCode.AUTH_USERNAME_EXISTED);
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            log.warn("[REGISTER_USER] Email '{}' đã tồn tại", request.getEmail());
            throw new AppException(ErrorCode.AUTH_EMAIL_EXISTED);
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(isNullOrEmpty(request.getFullName()) ? request.getUsername() : request.getFullName())
                .role(Role.USER)
                .provider(Provider.LOCAL)
                .enabled(true)
                .expirationDate(System.currentTimeMillis())
                .userTopicTypes(List.of("FREE"))
                .build();

        userRepository.save(user);
        log.info("[REGISTER_USER] Đăng ký thành công | id={} | username={} | email={}", user.getId(), user.getUsername(), user.getEmail());
    }


    // =============== Đăng nhập ====================
    public UserInfo login(LoginRequest request) {
        log.info("[LOGIN_USER] Bắt đầu đăng nhập | username={}", request.getUsername());

        User user = userRepository.findByUsernameOrEmail(request.getUsername(), request.getUsername())
                .orElseThrow(() -> {
                    log.error("[LOGIN_USER] Không tìm thấy tài khoản | username={}", request.getUsername());
                    return new AppException(ErrorCode.AUTH_INVALID_LOGIN);
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.error("[LOGIN_USER] Sai mật khẩu | username={}", request.getUsername());
            throw new AppException(ErrorCode.AUTH_INVALID_LOGIN);
        }

        UserInfo response = buildLoginResponse(user);
        log.info("[LOGIN_USER] Đăng nhập thành công | id={} | username={} | accessToken={} | refreshToken={}",
                user.getId(), user.getUsername(), response.getAccessToken(), response.getRefreshToken());

        return response;
    }


    public UserInfo buildLoginResponse(User user) {
        String accessToken = jwtUtil.generateToken(user, false);
        String refreshToken = jwtUtil.generateToken(user, true);
        return new UserInfo(
                user, getLatestActiveNotification(), accessToken, refreshToken
        );
    }
    public NotificationDTO getLatestActiveNotification() {
        return notificationRepository.findFirstByStatusTrueOrderByIdDesc()
                .map(NotificationDTO::new)
                .orElse(null);
    }
    // =============== Refresh token ====================
    public Map<String, String> refreshToken(HttpServletRequest request) {
        String refreshToken = resolveToken(request);
        if (refreshToken == null) {
            log.error("[REFRESH_TOKEN] Refresh token rỗng/null");
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }

        try {
            Claims claims = jwtUtil.extractAllClaims(refreshToken);
            long userId = claims.get("userId", Long.class);
            String jti = claims.getId();

            if (!"refresh".equals(claims.get("type", String.class))) {
                log.error("[REFRESH_TOKEN] Sai loại token | userId={}", userId);
                throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID);
            }

            if (blacklistService.isRefreshBlacklisted(userId, jti)) {
                log.warn("[REFRESH_TOKEN] Token đã bị thu hồi | userId={} | jti={}", userId, jti);
                throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID);
            }

            long expirationMillis = claims.getExpiration().getTime();
            blacklistService.addToBlacklist(userId, jti, expirationMillis);

            String newAccessToken = jwtUtil.generateTokenForRefresh(claims, false);
            String newRefreshToken = jwtUtil.generateTokenForRefresh(claims, true);

            log.info("[REFRESH_TOKEN] Thành công | userId={} | accessToken={} | refreshToken={}",
                    userId, newAccessToken, newRefreshToken);

            return Map.of(
                    "accessToken", newAccessToken,
                    "refreshToken", newRefreshToken
            );

        } catch (Exception exception) {
            log.error("[REFRESH_TOKEN] Thất bại | error={}", exception.getMessage());
            exception.printStackTrace();
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
    }

    // =============== Đăng xuất ====================
    public void logout(HttpServletRequest request) {
        String refreshToken = resolveToken(request);
        if (isNullOrEmpty(refreshToken)) {
            log.error("[LOGOUT] Refresh token rỗng/null");
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }

        try {
            Claims claims = jwtUtil.extractAllClaims(refreshToken);
            long userId = claims.get("userId", Long.class);
            String jti = claims.getId();
            long expirationMillis = claims.getExpiration().getTime();

            if (blacklistService.isRefreshBlacklisted(userId, jti)) {
                log.warn("[LOGOUT] Token đã bị logout trước đó | userId={} | jti={}", userId, jti);
                throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID);
            }

            blacklistService.addToBlacklist(userId, jti, expirationMillis);
            log.info("[LOGOUT] Đăng xuất thành công | userId={} | jti={}", userId, jti);

        } catch (ExpiredJwtException e) {
            log.error("[LOGOUT] Refresh token hết hạn | error={}", e.getMessage());
            throw new AppException(ErrorCode.REFRESH_TOKEN_INVALID);
        } catch (Exception exception) {
            log.error("[LOGOUT] Thất bại | error={}", exception.getMessage());
            exception.printStackTrace();
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
    }

    // =============== Quên mật khẩu ====================
    public boolean forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("[FORGOT_PASSWORD] Không tìm thấy email: {}", email);
                    return new AppException(ErrorCode.AUTH_EMAIL_NOT_FOUND);
                });

        String token = UUID.randomUUID().toString();
        resetTokenService.saveToken(email, token, 30);

        String link = "http://localhost:5173/reset-password?token=" + token + "&email=" + email;
        mailService.sendHtml(user.getEmail(), "Reset mật khẩu",
                "<h3>Reset mật khẩu</h3><p>Click vào link bên dưới để reset mật khẩu (hết hạn 30 phút):</p>" +
                        "<a href=\"" + link + "\">Reset Password</a>");

        log.info("[FORGOT_PASSWORD] Đã gửi link reset mật khẩu | email={} | token={}", email, token);
        return true;
    }


    // =============== Reset mật khẩu ====================
    public boolean resetPassword(String email, String token, String newPassword) {
        String savedToken = resetTokenService.getToken(email);
        if (savedToken == null) {
            log.error("[RESET_PASSWORD] Không tìm thấy token cho email={}", email);
            throw new AppException(ErrorCode.TOKEN_NOT_FOUND);
        }
        if (!savedToken.equals(token)) {
            log.error("[RESET_PASSWORD] Token không hợp lệ | email={}", email);
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("[RESET_PASSWORD] Không tìm thấy email: {}", email);
                    return new AppException(ErrorCode.AUTH_EMAIL_NOT_FOUND);
                });

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        resetTokenService.deleteToken(email);

        log.info("[RESET_PASSWORD] Thành công | email={}", email);
        return true;
    }


    // =============== Lấy thông tin user ====================
    public UserInfo getUserInfo(HttpServletRequest request) {
        String username = jwtUtil.getCurrentUsername(request, true);

        User user = userRepository.findByUsernameOrEmail(username,username)
                .orElseThrow(() -> new AppException(ErrorCode.TOKEN_INVALID));

        UserInfo response = new UserInfo(user, getLatestActiveNotification(), null, null);
        log.info("Lấy thông tin user thành công: username={}, email={}", response.getUsername(), response.getEmail());
        return response;
    }

    public User getCurrentUser(HttpServletRequest request, boolean isRequire) {
        String username = jwtUtil.getCurrentUsername(request, isRequire);
        if (username == null) return null;
        return userRepository.findByUsernameOrEmail(username,username).orElse(null);
    }

    // =============== Đổi mật khẩu ====================
    public boolean changePassword(HttpServletRequest request, String oldPassword, String newPassword) {
        User currentUser = Optional.ofNullable(getCurrentUser(request, true))
                .orElseThrow(() -> new AppException(ErrorCode.USER_UNAUTHORIZED));

        if (!passwordEncoder.matches(oldPassword, currentUser.getPassword())) {
            log.error("[CHANGE_PASSWORD] Sai mật khẩu cũ | userId={}", currentUser.getId());
            throw new AppException(ErrorCode.AUTH_INVALID_LOGIN);
        }

        currentUser.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(currentUser);

        log.info("[CHANGE_PASSWORD] Thành công | userId={}", currentUser.getId());
        return true;
    }
}
