package com.example.musicweb.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Ngoại lệ chưa xác định"),

    // Auth
    AUTH_USERNAME_EXISTED(200, "Tên người dùng đã tồn tại"),
    AUTH_EMAIL_EXISTED(200, "Email đã tồn tại"),
    AUTH_PASSWORD_NOT_MATCH(200, "Mật khẩu không khớp"),
    AUTH_EMAIL_NOT_FOUND(200, "Không tìm thấy email"),
    AUTH_USER_NOT_FOUND(200, "Không tìm thấy người dùng"),
    AUTH_INVALID_LOGIN(200, "Tài khoản hay mật khẩu không hợp lệ"),
    AUTH_PASSWORD_REQUIRED(200, "Mật khẩu không được để trống "),
    // Token
    REFRESH_TOKEN_INVALID(419, "Refresh token không hợp lệ hoặc đã hết hạn"),
    TOKEN_NOT_FOUND(200, "Thời gian đặt lại mật khẩu đã hết hạn hoặc key không hợp lệ"),
    TOKEN_EXPIRED(419, "Token đặt lại mật khẩu đã hết hạn"),
    TOKEN_INVALID(401, "Token không hợp lệ"),
    PROVIDER_INVALID(401, "Provider không hợp lệ"),

    // OAuth2 specific
    OAUTH2_TOKEN_REQUEST_FAILED(200, "Không lấy được access token từ provider"),
    OAUTH2_ACCESS_TOKEN_NOT_FOUND(200, "Không tìm thấy access token trong response"),
    OAUTH2_USERINFO_REQUEST_FAILED(200, "Không lấy được thông tin user từ provider"),
    OAUTH2_USERINFO_EMPTY(200, "Response user info rỗng hoặc không hợp lệ"),

    //User
    USER_OLD_PASS_INVALID(200,"Mật khẩu cũ không đúng"),
    USER_UNAUTHORIZED(200,"Bạn cần đăng nhập để sử dụng tính năng này"),
    USER_FORBIDDEN(200,"Bạn không có quyền truy cập"),
    USER_EXPIRATION_DATE(200,"Tài khoản của bạn đã hết hạn sử dụng"),
    DATA_NOTFOUND(200,"Không tìm thấy dữ liệu"),
    CUSTOM_ERROR(200,""),


    INVALID_REQUEST(200, "Yêu cầu không hợp lệ"),

    //Image
    IMAGE_UPLOAD_FAILED(200,"Không thể lưu file ảnh"),
    IMAGE_EMPTY(200, "File ảnh rỗng"),
    IMAGE_INVALID_FORMAT(200, "Định dạng ảnh không hợp lệ"),
    IMAGE_INVALID_CONTENT(200, "Nội dung file không hợp lệ"),

    //Topic
    TOPIC_NAME_EXISTED(200,"Topic đã tồn tại"),
    TOPIC_ID_REQUIRED(200,"Trường 'topicId' không được để trống"),
    TOPIC_NOT_FOUND(200,"Không tìm thấy topic"),

    //Vocab
    VOCAB_WORD_REQUIRED(200, "Trường 'word' không được để trống"),
    VOCAB_MEANING_REQUIRED(200, "Trường 'meaning' không được để trống"),
    VOCAB_PHONETIC_REQUIRED(200, "Trường 'phonetic' không được để trống"),
    VOCAB_SENTENCES_REQUIRED(200, "Trường 'exampleSentences' không được để trống"),
    VOCAB_SPEECH_REQUIRED(200, "Trường 'partOfSpeech' không được để trống"),
    VOCAB_SENTENCES_ERROR(200,"Lỗi xảy ra ở trường 'exampleSentences'"),
    VOCAB_ALREADY_EXISTED(200,"Từ vựng đã tồn tại"),

    //Transaction
    TRANSACTION_INVALID_STATUS(200, "Trạng thái giao dịch không hợp lệ"),
    TRANSACTION_INVALID_DATE_RANGE(200, "Khoảng thời gian không hợp lệ"),

    // Pagination
    PAGE_INVALID(200, "Số trang không hợp lệ"),
    PAGE_SIZE_INVALID(200, "Kích thước trang không hợp lệ (1-200)"),

    // Keyword
    KEYWORD_TOO_LONG(200, "Từ khóa tìm kiếm quá dài"),

    //File
    FILE_EMPTY(200, "File tải lên rỗng"),
    FILE_NAME_INVALID(200, "Tên file không hợp lệ"),
    FILE_TYPE_NOT_SUPPORTED(200, "Định dạng file không được hỗ trợ (chỉ .json hoặc .xlsx)"),
    FILE_PARSE_ERROR(200, "Lỗi phân tích nội dung file");


    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
