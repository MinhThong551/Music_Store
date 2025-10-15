package com.example.musicweb.exception;

import com.example.musicweb.common.utils.ResponseUtils;
import com.example.musicweb.dto.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger("com.example.musicweb.aspect.Loggable");

    // ========== Bắt Exception chung ==========
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception exception) {
        // Log ngắn gọn vào file log
        logger.error("Unhandled exception: {}", exception.getMessage());
        // In stacktrace đầy đủ ra console để debug
        exception.printStackTrace();
        return ResponseUtils.errorResponse("Xảy ra lỗi");
    }

    @ExceptionHandler({AccessDeniedException.class, AuthorizationDeniedException.class})
    public ResponseEntity<?> handleAccessDenied(Exception ex) {
        return ResponseUtils.errorResponse("Bạn không có quyền thực hiện hành động này");
    }

    // ========== Bắt AppException ==========
    @ExceptionHandler(AppException.class)
    public ResponseEntity<?> handleAppException(AppException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        logger.error("AppException: {}", errorCode.getMessage());
        exception.printStackTrace();
        return ResponseUtils.errorResponse(exception.getMessage(),errorCode.getCode());
    }

    // ========== Bắt HttpClientErrorException ==========
    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<?> handleHttpClientError(HttpClientErrorException ex) {
        logger.error("HttpClientErrorException: {} - {}", ex.getStatusCode(), ex.getStatusText());
        ex.printStackTrace();
//        Map<String, Object> error = new HashMap<>();
//        error.put("timestamp", LocalDateTime.now());
//        error.put("status", ex.getStatusCode().value());
//        error.put("error", ex.getStatusText());
//        error.put("message", "Có lỗi khi gọi API ngoài. Vui lòng thử lại sau.");
        return ResponseUtils.errorResponse("Có lỗi khi gọi API ngoài. Vui lòng thử lại sau.");
    }

    // ========== Bắt lỗi validation ==========
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException exception) {
        String errorMessage = exception.getFieldError() != null
                ? exception.getFieldError().getDefaultMessage()
                : "Dữ liệu không hợp lệ";

        logger.error("Validation error: {}", errorMessage);
        exception.printStackTrace();
        return ResponseUtils.errorResponse(errorMessage);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getCause();

        if (cause != null) {
            while (cause.getCause() != null) {
                cause = cause.getCause();
            }
            if (cause instanceof AppException appEx) {
                return ResponseUtils.errorResponse(appEx.getMessage());
            }
        }

        return ResponseUtils.errorResponse("Dữ liệu không hợp lệ");
    }

}

