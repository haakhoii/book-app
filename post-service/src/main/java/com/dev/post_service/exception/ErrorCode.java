package com.dev.post_service.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_EXISTS(1002, "User existed", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD(1004, "Password and confirm password is not correct", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(1005, "User not found", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1006, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1007, "You do not have permission", HttpStatus.FORBIDDEN),
    TOKEN_EXPIRED(1008, "Token already expired", HttpStatus.UNAUTHORIZED),
    GET_PROFILE_ERROR(1009, "Error while getting user profile", HttpStatus.BAD_REQUEST),
    POST_NOT_FOUND(1010, "Post not found", HttpStatus.NOT_FOUND);

    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    private final int code;

    private final String message;

    private final HttpStatusCode statusCode;
}
