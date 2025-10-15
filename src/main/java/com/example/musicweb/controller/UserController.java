package com.example.musicweb.controller;

import com.example.musicweb.common.utils.ResponseUtils;
import com.example.musicweb.dto.request.UserRequest;
import com.example.musicweb.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ================== CRUD ==================

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    public ResponseEntity<?> getAllUsers() {
        return ResponseUtils.successResponse("Success", userService.getAllUsersByRole());
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/add")
    public ResponseEntity<?> createUser(@Valid @RequestBody UserRequest request) {
        return ResponseUtils.successResponse("User đã được tạo", userService.createUser(request));
    }

//    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")z
//    @GetMapping("/{userId}")
//    public ResponseEntity<?> getUser(@PathVariable Long userId) {
//        return ResponseUtils.successResponse("Success", userService.getUser(userId));
//    }

    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")
    @PostMapping("/update")
    public ResponseEntity<?> updateUser(@Valid @RequestBody UserRequest request) {
        return ResponseUtils.successResponse("Cập nhật user thành công", userService.updateUser(request));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/delete")
    public ResponseEntity<?> deleteUser(@RequestBody UserRequest request) {
        userService.deleteUser(request.getId());
        return ResponseUtils.successResponse("User đã được xóa");
    }

    // ================== CURRENT USER ==================
    @PreAuthorize("hasAnyAuthority('ADMIN','USER')")
    @PostMapping("/info")
    public ResponseEntity<?> getCurrentUserInfo() {
        return ResponseEntity.ok(ResponseUtils.successResponse("Success", userService.getCurrentUserInfo()));
    }

}