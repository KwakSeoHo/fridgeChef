package com.fridgechef.recipe;

import com.fridgechef.common.constant.SessionConst;
import com.fridgechef.common.response.ApiResponse;
import com.fridgechef.recipe.history.dto.RecipeHistoryDetailResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    /**
     * refresh=false(기본): 지난번과 재료가 같으면 저장된 추천을 그대로 돌려준다.
     * refresh=true: "다른 레시피 받기". 이미 받은 레시피를 빼고 새로 추천받는다.
     */
    @PostMapping("/recommend")
    public ApiResponse<RecipeHistoryDetailResponse> recommend(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @RequestParam(defaultValue = "false") boolean refresh) {
        return ApiResponse.ok(recipeService.recommend(memberId, refresh));
    }
}
