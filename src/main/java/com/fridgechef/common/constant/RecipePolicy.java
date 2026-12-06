package com.fridgechef.common.constant;

/**
 * 레시피 추천(Claude API 호출) 관련 기준값.
 */
public final class RecipePolicy {

    /** 한 회원이 레시피 추천을 다시 요청하려면 기다려야 하는 최소 시간(초). API 비용 남용 방지용 */
    public static final int MIN_REQUEST_INTERVAL_SECONDS = 10;

    /** 회원 1명이 하루에 요청할 수 있는 레시피 추천 횟수 */
    public static final int DAILY_LIMIT_PER_MEMBER = 20;

    /** 서비스 전체에서 하루에 허용하는 레시피 추천 횟수 (예상 못한 비용 폭주를 막는 마지막 안전장치) */
    public static final int DAILY_LIMIT_TOTAL = 1000;

    /** 프롬프트에 넣는 재료 최대 개수. 재료가 많아도 입력 토큰이 일정 수준을 넘지 않게 한다 */
    public static final int MAX_PROMPT_INGREDIENTS = 30;

    /** Claude 응답 최대 토큰. 레시피 3개는 보통 1,000토큰 안팎이라 여유를 두고 4,000으로 제한 */
    public static final long MAX_OUTPUT_TOKENS = 4000L;

    /** Claude API 응답을 기다리는 최대 시간(초) */
    public static final int API_TIMEOUT_SECONDS = 60;

    /** Claude API 호출 실패 시 재시도 횟수 (SDK 기본값 2 → 1) */
    public static final int API_MAX_RETRIES = 1;

    /** 지난 추천 목록에 보여줄 최대 개수 (최근 것부터) */
    public static final int HISTORY_LIST_SIZE = 50;

    /** "다른 레시피 받기" 때 "이건 빼고 추천해줘"로 보내는 이전 레시피 이름 최대 개수 */
    public static final int MAX_EXCLUDED_RECIPE_NAMES = 15;

    private RecipePolicy() {
    }
}
