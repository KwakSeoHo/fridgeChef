package com.fridgechef.common.constant;

/**
 * 레시피 추천(Claude API 호출) 관련 기준값.
 */
public final class RecipePolicy {

    /** 한 회원이 레시피 추천을 다시 요청하려면 기다려야 하는 최소 시간(초). API 비용 남용 방지용 */
    public static final int MIN_REQUEST_INTERVAL_SECONDS = 10;

    private RecipePolicy() {
    }
}
