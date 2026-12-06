package com.fridgechef.recipe.history.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 추천 1건의 상세. 레시피 추천 API와 지난 추천 상세 API가 함께 사용한다.
 *
 * @param reused 같은 재료로 받았던 추천을 다시 보여준 것이면 true (Claude를 호출하지 않음)
 */
public record RecipeHistoryDetailResponse(
        Long id,
        LocalDateTime createdAt,
        String usedIngredients,
        List<SavedRecipeResponse> recipes,
        boolean reused
) {
}
