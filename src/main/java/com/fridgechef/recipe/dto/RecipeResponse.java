package com.fridgechef.recipe.dto;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

/**
 * 추천 레시피 1개. Claude 응답(JSON)의 형식으로도 그대로 사용한다.
 */
public record RecipeResponse(
        @JsonPropertyDescription("요리 이름")
        String name,

        @JsonPropertyDescription("조리 시간(분). 5~10 사이")
        int cookingMinutes,

        @JsonPropertyDescription("필요한 재료와 분량. 예: \"계란 2개\"")
        List<String> ingredients,

        @JsonPropertyDescription("조리 순서. 한 단계에 한 문장")
        List<String> steps
) {
}
