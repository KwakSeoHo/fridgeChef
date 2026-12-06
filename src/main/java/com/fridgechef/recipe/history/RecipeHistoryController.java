package com.fridgechef.recipe.history;

import com.fridgechef.common.constant.SessionConst;
import com.fridgechef.common.response.ApiResponse;
import com.fridgechef.recipe.history.dto.FavoriteRequest;
import com.fridgechef.recipe.history.dto.RecipeHistoryDetailResponse;
import com.fridgechef.recipe.history.dto.RecipeHistorySummaryResponse;
import com.fridgechef.recipe.history.dto.SavedRecipeResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeHistoryController {

    private final RecipeHistoryService recipeHistoryService;

    @GetMapping("/history")
    public ApiResponse<List<RecipeHistorySummaryResponse>> history(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId) {
        return ApiResponse.ok(recipeHistoryService.getHistory(memberId));
    }

    @GetMapping("/history/{id}")
    public ApiResponse<RecipeHistoryDetailResponse> historyDetail(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @PathVariable Long id) {
        return ApiResponse.ok(recipeHistoryService.getDetail(memberId, id));
    }

    @DeleteMapping("/history/{id}")
    public ApiResponse<Void> deleteHistory(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @PathVariable Long id) {
        recipeHistoryService.delete(memberId, id);
        return ApiResponse.ok("삭제되었습니다.", null);
    }

    @GetMapping("/favorites")
    public ApiResponse<List<SavedRecipeResponse>> favorites(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId) {
        return ApiResponse.ok(recipeHistoryService.getFavorites(memberId));
    }

    @PatchMapping("/items/{id}/favorite")
    public ApiResponse<Void> updateFavorite(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @PathVariable Long id,
            @Valid @RequestBody FavoriteRequest request) {
        recipeHistoryService.updateFavorite(memberId, id, request.favorite());
        return ApiResponse.ok(null);
    }
}
