package com.fridgechef.recipe;

import com.fridgechef.recipe.dto.RecipeRecommendResponse;

/**
 * Claude 호출 결과. 응답이 중간에 끊겨도 토큰은 쓰였으므로 사용량을 함께 담는다.
 *
 * @param recommendation 정상 응답이면 추천 결과, 거절·길이 초과로 끝나면 null
 */
public record ClaudeRecipeResult(RecipeRecommendResponse recommendation, long inputTokens, long outputTokens) {

    public boolean isCompleted() {
        return recommendation != null;
    }
}
