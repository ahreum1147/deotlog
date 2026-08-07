package com.nausealab.deotlog.global.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // Auth
    DUPLICATE_EMAIL(HttpStatus.CONFLICT,
            "AUTH_001",
            "이미 사용 중인 이메일입니다."),

    INVALID_LOGIN(HttpStatus.UNAUTHORIZED,
            "AUTH_002",
            "이메일 또는 비밀번호가 일치하지 않습니다."),

    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED,
            "AUTH_003",
            "Refresh Token이 유효하지 않습니다."),

    UNAUTHORIZED(HttpStatus.UNAUTHORIZED,
            "AUTH_004",
            "인증이 필요합니다."),

    // Common
    INVALID_REQUEST(HttpStatus.BAD_REQUEST,
            "COMMON_001",
            "잘못된 요청입니다."),

    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR,
            "COMMON_999",
            "서버 내부 오류입니다."),

    RECORD_NOT_FOUND(HttpStatus.NOT_FOUND,
            "RECORD_001",
            "기록을 찾을 수 없습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;

    ErrorCode(HttpStatus status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}