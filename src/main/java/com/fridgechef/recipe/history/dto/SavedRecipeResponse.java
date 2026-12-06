package com.fridgechef.recipe.history.dto;

import java.util.List;

/** 저장된 레시피 1개 (즐겨찾기 버튼을 위해 id와 favorite를 함께 보낸다) */
public record SavedRecipeResponse(
        Long id,
        String name,
        int cookingMinutes,
        List<String> ingredients,
        List<String> steps,
        boolean favorite
) {
}
