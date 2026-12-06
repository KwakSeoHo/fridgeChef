package com.fridgechef.recipe.log;

/**
 * 레시피 추천 호출 기록 상태.
 * REQUESTED: Claude 호출 직전에 기록 / SUCCESS: 정상 응답 / FAILED: 실패
 */
public enum RecipeRequestStatus {
    REQUESTED,
    SUCCESS,
    FAILED
}
