package com.fridgechef.shopping.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** 레시피 재료 중 고른 것들을 장보기 목록에 담기 */
public record RecipeShoppingRequest(
        @NotNull(message = "레시피를 선택해주세요.")
        Long recipeItemId,

        @NotEmpty(message = "담을 재료를 선택해주세요.")
        @Size(max = 30, message = "한 번에 담을 수 있는 재료가 너무 많아요.")
        List<@NotBlank String> ingredients
) {
}
