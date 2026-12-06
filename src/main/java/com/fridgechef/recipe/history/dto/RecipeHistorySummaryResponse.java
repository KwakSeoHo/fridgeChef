package com.fridgechef.recipe.history.dto;

import java.time.LocalDateTime;
import java.util.List;

/** 지난 추천 목록의 한 줄 */
public record RecipeHistorySummaryResponse(
        Long id,
        LocalDateTime createdAt,
        String usedIngredients,
        List<String> recipeNames,
        boolean hasFavorite
) {
}
