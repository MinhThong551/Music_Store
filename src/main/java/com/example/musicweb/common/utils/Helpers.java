package com.example.musicweb.common.utils;

import com.example.musicweb.exception.AppException;
import com.example.musicweb.exception.ErrorCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public class Helpers {


    public static Long validateTimestamp(Long value, String fieldName) {
        if (value == null) throw new AppException(ErrorCode.CUSTOM_ERROR, fieldName + " là bắt buộc");

        // check 13 digits millis: phải trong khoảng [10^12, 10^13)
        if (value < 1_000_000_000_000L || value >= 10_000_000_000_000L) {
            throw new AppException(ErrorCode.CUSTOM_ERROR, fieldName + " không hợp lệ");
        }

        return value;
    }

    public static void ensureValidPage(Page<?> pageData, Pageable pageable) {
        int totalPages = pageData.getTotalPages();
        int currentPage = pageable.getPageNumber();

        if ((totalPages == 0 && currentPage > 0) || (totalPages > 0 && currentPage >= totalPages)) {
            throw new AppException(ErrorCode.PAGE_INVALID);
        }
    }
}
