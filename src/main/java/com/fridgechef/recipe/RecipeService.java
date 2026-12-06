package com.fridgechef.recipe;

import com.fridgechef.common.exception.BusinessException;
import com.fridgechef.common.exception.ErrorCode;
import com.fridgechef.ingredient.IngredientService;
import com.fridgechef.ingredient.dto.IngredientResponse;
import com.fridgechef.recipe.dto.RecipeRecommendResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecipeService {

    private static final String SYSTEM_PROMPT = """
            당신은 자취생(1인 가구)을 위한 요리 도우미입니다.
            사용자가 가진 재료로 5~10분 안에 만들 수 있는 아주 간단한 1인분 레시피를 3개 추천하세요.
            규칙:
            - 유통기한이 임박한 재료(남은 일수가 적은 재료)를 우선 사용하세요.
            - 유통기한이 지난 재료는 사용하지 마세요.
            - 목록에 없는 재료는 소금, 후추, 간장, 설탕, 식용유 같은 기본 양념만 쓸 수 있습니다.
            - 조리 도구는 전자레인지, 프라이팬, 냄비 정도만 사용하세요.
            - 모든 내용은 한국어로 작성하세요.
            """;

    private final IngredientService ingredientService;
    private final ClaudeRecipeClient claudeRecipeClient;
    private final RecipeRequestLimiter recipeRequestLimiter;

    public RecipeRecommendResponse recommend(Long memberId) {
        List<IngredientResponse> ingredients = ingredientService.getActiveIngredients(memberId);
        if (ingredients.isEmpty()) {
            throw new BusinessException(ErrorCode.NO_INGREDIENTS);
        }
        recipeRequestLimiter.checkAndRecord(memberId);
        return claudeRecipeClient.requestRecipes(SYSTEM_PROMPT, buildUserPrompt(ingredients));
    }

    /**
     * 예) "- 계란 (수량: 3개, 냉장, 남은 일수: 2일)"
     * 남은 일수를 함께 보내야 Claude가 임박한 재료를 우선 사용할 수 있다.
     * (목록은 이미 유통기한이 빠른 순으로 정렬되어 있다)
     */
    private String buildUserPrompt(List<IngredientResponse> ingredients) {
        String lines = ingredients.stream()
                .map(this::toPromptLine)
                .collect(Collectors.joining("\n"));
        return "내 냉장고에 있는 재료 목록입니다.\n" + lines;
    }

    private String toPromptLine(IngredientResponse ingredient) {
        String quantity = ingredient.quantity() == null || ingredient.quantity().isBlank()
                ? "모름" : ingredient.quantity();
        String daysLeft = ingredient.daysLeft() < 0 ? "유통기한 지남" : ingredient.daysLeft() + "일";
        return "- %s (수량: %s, %s, 남은 일수: %s)".formatted(
                ingredient.name(), quantity, ingredient.storageLabel(), daysLeft);
    }
}
