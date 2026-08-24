package com.crashscope.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(500, "UNCATEGORIZED_EXCEPTION", "Lỗi hệ thống"),
    INVALID_KEY(400, "INVALID_KEY", "Uncategorized error"),
    USER_EXISTED(400, "USER_EXISTED", "User đã tồn tại"),
    USER_NOT_FOUND(404, "USER_NOT_FOUND", "User không tồn tại"),
    UNAUTHENTICATED(401, "UNAUTHENTICATED", "Chưa xác thực"),
    UNAUTHORIZED(403, "UNAUTHORIZED", "Không có quyền truy cập"),
    INVALID_CREDENTIALS(400, "INVALID_CREDENTIALS", "Thông tin đăng nhập không đúng");

    private final int statusCode;
    private final String code;
    private final String message;

    ErrorCode(int statusCode, String code, String message) {
        this.statusCode = statusCode;
        this.code = code;
        this.message = message;
    }
}
