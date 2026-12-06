package com.fridgechef.ingredient;

/**
 * 식재료 상태. [소비완료]를 누르면 CONSUMED로 바뀌어 목록에서 빠진다.
 */
public enum IngredientStatus {
    ACTIVE,
    CONSUMED
}
