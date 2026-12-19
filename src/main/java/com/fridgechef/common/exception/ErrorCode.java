package com.fridgechef.common.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값을 확인해주세요."),
    LOGIN_REQUIRED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 가입된 이메일입니다."),
    PASSWORD_TOO_LONG(HttpStatus.BAD_REQUEST, "비밀번호가 너무 깁니다. 한글은 24자, 영문·숫자는 72자 이하로 입력해주세요."),
    RECIPE_HISTORY_NOT_FOUND(HttpStatus.NOT_FOUND, "추천 기록을 찾을 수 없습니다."),
    RECIPE_NOT_FOUND(HttpStatus.NOT_FOUND, "레시피를 찾을 수 없습니다."),
    INGREDIENT_NOT_FOUND(HttpStatus.NOT_FOUND, "식재료를 찾을 수 없습니다."),
    INGREDIENT_LIMIT_EXCEEDED(HttpStatus.BAD_REQUEST, "등록할 수 있는 재료 개수를 넘었어요. 다 먹은 재료는 소비완료 처리해주세요."),
    SHOPPING_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "장보기 항목을 찾을 수 없습니다."),
    SHOPPING_ITEM_DUPLICATE(HttpStatus.CONFLICT, "이미 장보기 목록에 있어요."),
    SHOPPING_LIMIT_EXCEEDED(HttpStatus.BAD_REQUEST, "장보기 목록이 가득 찼어요. 산 항목은 정리해주세요."),
    NO_INGREDIENTS(HttpStatus.BAD_REQUEST, "냉장고에 식재료를 먼저 등록해주세요."),
    NO_USABLE_INGREDIENTS(HttpStatus.BAD_REQUEST, "유통기한이 남은 재료가 없어요. 재료를 새로 등록해주세요."),
    TOO_MANY_RECIPE_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "레시피 추천은 잠시 후 다시 요청해주세요."),
    DAILY_RECIPE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "오늘 레시피 추천 횟수를 모두 사용했어요. 내일 다시 이용해주세요."),
    SERVICE_RECIPE_LIMIT_EXCEEDED(HttpStatus.SERVICE_UNAVAILABLE, "오늘은 레시피 추천 사용량이 많아 잠시 중단되었어요. 내일 다시 이용해주세요."),
    AI_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "레시피 추천에 실패했습니다. 잠시 후 다시 시도해주세요."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
