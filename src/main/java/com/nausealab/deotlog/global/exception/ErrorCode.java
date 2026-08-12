package com.nausealab.deotlog.global.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // ==================== Auth ====================

    DUPLICATE_EMAIL(
            HttpStatus.CONFLICT,
            "AUTH_001",
            "이미 사용 중인 이메일입니다."
    ),

    INVALID_LOGIN(
            HttpStatus.UNAUTHORIZED,
            "AUTH_002",
            "이메일 또는 비밀번호가 일치하지 않습니다."
    ),

    INVALID_REFRESH_TOKEN(
            HttpStatus.UNAUTHORIZED,
            "AUTH_003",
            "Refresh Token이 유효하지 않습니다."
    ),

    UNAUTHORIZED(
            HttpStatus.UNAUTHORIZED,
            "AUTH_004",
            "인증이 필요합니다."
    ),

    // ==================== Record ====================

    RECORD_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "RECORD_001",
            "기록을 찾을 수 없습니다."
    ),

    RECORD_ALREADY_COMPLETED(
            HttpStatus.CONFLICT,
            "RECORD_002",
            "이미 최종 완료된 기록입니다."
    ),

    // ==================== AI ====================

    AI_ANALYSIS_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "AI_001",
            "AI 분석 결과를 찾을 수 없습니다."
    ),

    OPENAI_RESPONSE_NOT_FOUND(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "AI_002",
            "OpenAI 응답을 찾을 수 없습니다."
    ),

    OPENAI_RESPONSE_PARSE_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "AI_003",
            "OpenAI 응답을 처리하지 못했습니다."
    ),

    OPENAI_REQUEST_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "AI_004",
            "OpenAI 호출에 실패했습니다."
    ),

    // ==================== Report ====================

    INVALID_DATE_RANGE(
            HttpStatus.BAD_REQUEST,
            "REPORT_001",
            "분석 기간이 올바르지 않습니다."
    ),

    // ==================== Category ====================

    TIME_CATEGORY_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "CATEGORY_001",
            "시간대를 찾을 수 없습니다."
    ),

    INTENSITY_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "CATEGORY_002",
            "입덧 강도를 찾을 수 없습니다."
    ),

    SYMPTOM_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "CATEGORY_003",
            "증상을 찾을 수 없습니다."
    ),

    PREGNANCY_WEEK_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "CATEGORY_004",
            "임신 주차 정보를 찾을 수 없습니다."
    ),

    // ==================== Voice ====================

    VOICE_FILE_READ_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "VOICE_001",
            "음성 파일을 읽는 중 오류가 발생했습니다."
    ),

    VOICE_TRANSCRIPTION_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "VOICE_002",
            "음성 인식에 실패했습니다."
    ),

    // ==================== Common ====================

    INVALID_REQUEST(
            HttpStatus.BAD_REQUEST,
            "COMMON_001",
            "잘못된 요청입니다."
    ),

    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "COMMON_999",
            "서버 내부 오류입니다."
    );

    private final HttpStatus status;
    private final String code;
    private final String message;

    ErrorCode(HttpStatus status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}