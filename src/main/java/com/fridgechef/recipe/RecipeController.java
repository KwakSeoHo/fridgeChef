package com.fridgechef.recipe;

import com.fridgechef.common.constant.SessionConst;
import com.fridgechef.common.response.ApiResponse;
import com.fridgechef.recipe.dto.RecipeRecommendResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    @PostMapping("/recommend")
    public ApiResponse<RecipeRecommendResponse> recommend(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId) {
        return ApiResponse.ok(recipeService.recommend(memberId));
    }
}
