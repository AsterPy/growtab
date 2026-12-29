package com.mylian.growtab.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    VALIDATION_ERROR(HttpStatus.BAD_REQUEST),
    BAD_REQUEST(HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED),
    FORBIDDEN(HttpStatus.FORBIDDEN),
    NOT_FOUND(HttpStatus.NOT_FOUND),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR),

    // Auth
    CONSENT_REQUIRED(HttpStatus.BAD_REQUEST),
    INVALID_GOOGLE_CODE(HttpStatus.UNAUTHORIZED),
    INVALID_TIMEZONE(HttpStatus.BAD_REQUEST);

    private final HttpStatus status;
}
