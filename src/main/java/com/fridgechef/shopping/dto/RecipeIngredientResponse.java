package com.fridgechef.shopping.dto;

/**
 * 레시피 재료 1개와 담기 화면에 필요한 표시 정보.
 *
 * @param text     레시피에 적힌 재료 문장 그대로 (예: "계란 2개")
 * @param inFridge 냉장고에 있는 재료로 보이면 true (담기 화면에서 기본으로 체크 해제)
 * @param inList   이미 장보기 목록(안 산 항목)에 있으면 true
 */
public record RecipeIngredientResponse(
        String text,
        boolean inFridge,
        boolean inList
) {
}
