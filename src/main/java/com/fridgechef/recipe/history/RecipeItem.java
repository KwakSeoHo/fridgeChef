package com.fridgechef.recipe.history;

import lombok.Getter;
import lombok.Setter;

/**
 * RECIPE_ITEM 테이블 매핑 객체(VO). Controller나 JSP에 직접 노출하지 않는다.
 * ingredients, steps는 한 줄에 하나씩 저장한다.
 */
@Getter
@Setter
public class RecipeItem {
    private Long id;
    private Long recommendationId;
    private int sortOrder;
    private String name;
    private int cookingMinutes;
    private String ingredients;
    private String steps;
    private boolean favorite;
}
