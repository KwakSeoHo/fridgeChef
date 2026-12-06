package com.fridgechef.recipe.dto;

import java.util.List;

public record RecipeRecommendResponse(List<RecipeResponse> recipes) {
}
