package com.fridgechef.shopping;

import com.fridgechef.common.constant.SessionConst;
import com.fridgechef.common.response.ApiResponse;
import com.fridgechef.shopping.dto.CheckRequest;
import com.fridgechef.shopping.dto.MoveToFridgeRequest;
import com.fridgechef.shopping.dto.RecipeIngredientResponse;
import com.fridgechef.shopping.dto.RecipeShoppingRequest;
import com.fridgechef.shopping.dto.ShoppingItemRequest;
import com.fridgechef.shopping.dto.ShoppingItemResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;

@RestController
@RequestMapping("/api/shopping-items")
@RequiredArgsConstructor
public class ShoppingItemController {

    private final ShoppingItemService shoppingItemService;

    @GetMapping
    public ApiResponse<List<ShoppingItemResponse>> list(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId) {
        return ApiResponse.ok(shoppingItemService.getItems(memberId));
    }

    @PostMapping
    public ApiResponse<ShoppingItemResponse> create(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @Valid @RequestBody ShoppingItemRequest request) {
        return ApiResponse.ok("장보기 목록에 추가했어요.", shoppingItemService.create(memberId, request));
    }

    @GetMapping("/from-recipe/{recipeItemId}")
    public ApiResponse<List<RecipeIngredientResponse>> recipeIngredients(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @PathVariable Long recipeItemId) {
        return ApiResponse.ok(shoppingItemService.getRecipeIngredients(memberId, recipeItemId));
    }

    @PostMapping("/from-recipe")
    public ApiResponse<Integer> addFromRecipe(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @Valid @RequestBody RecipeShoppingRequest request) {
        int added = shoppingItemService.addFromRecipe(memberId, request);
        String message = added == 0 ? "이미 장보기 목록에 있는 재료예요." : added + "개를 장보기 목록에 담았어요.";
        return ApiResponse.ok(message, added);
    }

    @PatchMapping("/{id}/check")
    public ApiResponse<Void> check(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @PathVariable Long id,
            @Valid @RequestBody CheckRequest request) {
        shoppingItemService.updateChecked(memberId, id, request.checked());
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @PathVariable Long id) {
        shoppingItemService.delete(memberId, id);
        return ApiResponse.ok("삭제되었습니다.", null);
    }

    @DeleteMapping("/checked")
    public ApiResponse<Integer> deleteChecked(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId) {
        return ApiResponse.ok("체크한 항목을 지웠어요.", shoppingItemService.deleteChecked(memberId));
    }

    @PostMapping("/move-to-fridge")
    public ApiResponse<Integer> moveToFridge(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @Valid @RequestBody MoveToFridgeRequest request) {
        int moved = shoppingItemService.moveToFridge(memberId, request);
        return ApiResponse.ok(moved + "개를 냉장고에 넣었어요.", moved);
    }
}
