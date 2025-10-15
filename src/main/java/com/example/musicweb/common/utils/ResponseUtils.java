package com.example.musicweb.common.utils;

import com.example.musicweb.dto.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class ResponseUtils {
    public static ResponseEntity<?> successResponse(String msg, Object data) {
        return ResponseEntity.ok(new ApiResponse<>(true, msg, data));
    }

    public static ResponseEntity<?> successResponse(String msg) {
        return ResponseEntity.ok(new ApiResponse<>(true, msg, null));
    }


    public static ResponseEntity<?> errorResponse(String msg, int code) {
        return ResponseEntity.status(code).body(new ApiResponse<>(false, msg, null));
    }

    public static ResponseEntity<?> errorResponse(String msg) {
        return ResponseEntity.ok(new ApiResponse<>(false, msg, null));

    }
}
