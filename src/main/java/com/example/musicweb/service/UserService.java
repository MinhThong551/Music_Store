package com.example.musicweb.service;


import com.example.musicweb.dto.request.UserRequest;

import com.example.musicweb.dto.response.UserInfo;
import com.example.musicweb.dto.response.UserListResponse;
import com.example.musicweb.entity.User;
import com.example.musicweb.enums.Provider;
import com.example.musicweb.enums.Role;
import com.example.musicweb.exception.AppException;
import com.example.musicweb.exception.ErrorCode;
import com.example.musicweb.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    // ================== CRUD ==================
    public UserListResponse getAllUsersByRole() {
        log.info("[GET_USERS_BY_ROLE] Lấy danh sách người dùng theo role");
        List<UserInfo> admins = userRepository.findByRole(Role.ADMIN).stream().map(UserInfo::new).toList();
        List<UserInfo> users = userRepository.findByRole(Role.USER).stream().map(UserInfo::new).toList();

        log.info("[GET_USERS_BY_ROLE] Tìm thấy {} admin và {} user", admins.size(), users.size());
        return new UserListResponse(admins, users);
    }

    public void deleteUser(Long userId) {
        log.info("[DELETE_USER] Yêu cầu xóa user id={}", userId);
        User userToDelete = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("[DELETE_USER] Không tìm thấy user với id={}", userId);
                    return new AppException(ErrorCode.AUTH_USER_NOT_FOUND);
                });

        userRepository.delete(userToDelete);
        log.info("[DELETE_USER] Đã xóa thành công user id={} | username={}", userId, userToDelete.getUsername());
    }

    public User createUser(UserRequest request) {
        log.info("[CREATE_USER] Bắt đầu tạo user | username={} | email={}", request.getUsername(), request.getEmail());

        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("[CREATE_USER] Username '{}' đã tồn tại", request.getUsername());
            throw new AppException(ErrorCode.AUTH_USERNAME_EXISTED);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("[CREATE_USER] Email '{}' đã tồn tại", request.getEmail());
            throw new AppException(ErrorCode.AUTH_EMAIL_EXISTED);
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole() != null ? request.getRole() : Role.USER)
                .userTopicTypes(request.getUserTopicTypes() != null ? request.getUserTopicTypes() : List.of("FREE"))
                .enabled(true)
                .provider(Provider.LOCAL)
                .build();

        User saved = save(user);
        log.info("[CREATE_USER] Tạo mới thành công | id={} | username={} | email={}", saved.getId(), saved.getUsername(), saved.getEmail());
        return saved;
    }

    public User updateUser(UserRequest request) {
        User currentUser = getCurrentUser();
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        log.info("[UPDATE_USER] User id={} yêu cầu update cho id={}", currentUser.getId(), request.getId());

        User user;
        if (request.getId() != null) {
            // Update
            user = userRepository.findById(request.getId())
                    .orElseThrow(() -> {
                        log.error("[UPDATE_USER] Không tìm thấy user cần update với id={}", request.getId());
                        return new AppException(ErrorCode.AUTH_USER_NOT_FOUND);
                    });

            if (!isAdmin && !currentUser.getId().equals(request.getId())) {
                log.error("[UPDATE_USER] User id={} không có quyền update user id={}", currentUser.getId(), request.getId());
                throw new AppException(ErrorCode.USER_FORBIDDEN);
            }
        } else {
            // Create
            if (!isAdmin) {
                log.error("[UPDATE_USER] User id={} không có quyền tạo user mới", currentUser.getId());
                throw new AppException(ErrorCode.USER_FORBIDDEN);
            }
            log.info("[UPDATE_USER] Tạo mới user bởi admin id={}", currentUser.getId());
            if (request.getPassword() == null || request.getPassword().isBlank()) {
                log.error("[UPDATE_USER] Tạo user mới thất bại - Password không được để trống");
                throw new AppException(ErrorCode.AUTH_PASSWORD_REQUIRED);
            }
            user = new User();
            user.setEnabled(true);
            user.setProvider(Provider.LOCAL);
            user.setUserTopicTypes(List.of("FREE"));
        }

        // Check unique username
        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                log.warn("[UPDATE_USER] Username '{}' đã tồn tại", request.getUsername());
                throw new AppException(ErrorCode.AUTH_USERNAME_EXISTED);
            }
            user.setUsername(request.getUsername());
        }

        // Check unique email
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                log.warn("[UPDATE_USER] Email '{}' đã tồn tại", request.getEmail());
                throw new AppException(ErrorCode.AUTH_EMAIL_EXISTED);
            }
            user.setEmail(request.getEmail());
        }

        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getPassword() != null) user.setPassword(passwordEncoder.encode(request.getPassword()));

        if (isAdmin) {
            if (request.getRole() != null) user.setRole(request.getRole());
            if (request.getUserTopicTypes() != null) user.setUserTopicTypes(request.getUserTopicTypes());
        }

        User saved = save(user);
        log.info("[UPDATE_USER] Thành công | id={} | username={}", saved.getId(), saved.getUsername());
        return saved;
    }

    // ================== OAuth2 ==================
    public User saveOrUpdateOAuth2User(String email, String name, String provider) {
        log.info("[OAUTH2_USER] Đăng nhập qua OAuth2 | provider={} | email={}", provider, email);

        Provider providerEnum;
        try {
            providerEnum = Provider.valueOf(provider.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.error("[OAUTH2_USER] Provider '{}' không hợp lệ", provider);
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }

        return userRepository.findByEmail(email)
                .map(user -> {
                    user.setUsername(name);
                    user.setProvider(providerEnum);
                    User updatedUser = userRepository.save(user);
                    log.info("[OAUTH2_USER] Cập nhật thông tin user id={} | email={}", updatedUser.getId(), updatedUser.getEmail());
                    return updatedUser;
                })
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .email(email)
                            .username(name)
                            .provider(providerEnum)
                            .role(Role.USER)
                            .enabled(true)
                            .build();
                    User savedUser = userRepository.save(newUser);
                    log.info("[OAUTH2_USER] Tạo mới user OAuth2 id={} | email={}", savedUser.getId(), savedUser.getEmail());
                    return savedUser;
                });
    }

    // ================== CURRENT USER ==================
    public UserInfo getCurrentUserInfo() {
        User user = getCurrentUser();
        log.info("[CURRENT_USER] Lấy thông tin user hiện tại id={} | username={}", user.getId(), user.getUsername());
        return new UserInfo(user, authService.getLatestActiveNotification(), null, null);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.error("[CURRENT_USER] Không tìm thấy user hiện tại username={}", username);
                    return new AppException(ErrorCode.AUTH_USER_NOT_FOUND);
                });
    }

    // ================== SAVE ==================
    public User save(User user) {
        log.debug("[SAVE_USER] Lưu user id={} | username={}", user.getId(), user.getUsername());
        return userRepository.save(user);
    }
}
