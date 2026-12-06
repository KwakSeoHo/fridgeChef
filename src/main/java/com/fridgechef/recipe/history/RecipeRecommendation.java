package com.fridgechef.recipe.history;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * RECIPE_RECOMMENDATION 테이블 매핑 객체(VO). Controller나 JSP에 직접 노출하지 않는다.
 */
@Getter
@Setter
public class RecipeRecommendation {
    private Long id;
    private Long memberId;
    private String ingredientKey;
    private String usedIngredients;
    private LocalDateTime createdAt;
    /** 목록 조회 시 함께 가져오는 레시피들 */
    private List<RecipeItem> items;
}
