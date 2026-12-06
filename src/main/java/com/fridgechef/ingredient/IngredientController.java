package com.fridgechef.ingredient;

import com.fridgechef.common.constant.SessionConst;
import com.fridgechef.common.response.ApiResponse;
import com.fridgechef.ingredient.dto.IngredientRequest;
import com.fridgechef.ingredient.dto.IngredientResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping
    public ApiResponse<List<IngredientResponse>> list(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId) {
        return ApiResponse.ok(ingredientService.getActiveIngredients(memberId));
    }

    @GetMapping("/{id}")
    public ApiResponse<IngredientResponse> detail(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @PathVariable Long id) {
        return ApiResponse.ok(ingredientService.getIngredient(memberId, id));
    }

    @PostMapping
    public ApiResponse<IngredientResponse> create(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @Valid @RequestBody IngredientRequest request) {
        return ApiResponse.ok("식재료가 등록되었습니다.", ingredientService.create(memberId, request));
    }

    @PutMapping("/{id}")
    public ApiResponse<IngredientResponse> update(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @PathVariable Long id,
            @Valid @RequestBody IngredientRequest request) {
        return ApiResponse.ok("식재료가 수정되었습니다.", ingredientService.update(memberId, id, request));
    }

    @PatchMapping("/{id}/consume")
    public ApiResponse<Void> consume(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @PathVariable Long id) {
        ingredientService.consume(memberId, id);
        return ApiResponse.ok("소비 완료 처리되었습니다.", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId,
            @PathVariable Long id) {
        ingredientService.delete(memberId, id);
        return ApiResponse.ok("삭제되었습니다.", null);
    }
}
