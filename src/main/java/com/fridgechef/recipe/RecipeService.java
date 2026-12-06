package com.fridgechef.recipe;

import com.anthropic.errors.AnthropicException;
import com.fridgechef.common.constant.RecipePolicy;
import com.fridgechef.common.exception.BusinessException;
import com.fridgechef.common.exception.ErrorCode;
import com.fridgechef.ingredient.IngredientService;
import com.fridgechef.ingredient.dto.IngredientResponse;
import com.fridgechef.recipe.dto.RecipeRecommendResponse;
import com.fridgechef.recipe.log.RecipeRequestLog;
import com.fridgechef.recipe.log.RecipeRequestLogMapper;
import com.fridgechef.recipe.log.RecipeRequestStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecipeService {

    private static final String SYSTEM_PROMPT = """
            당신은 자취생(1인 가구)을 위한 요리 도우미입니다.
            사용자가 가진 재료로 5~10분 안에 만들 수 있는 아주 간단한 1인분 레시피를 3개 추천하세요.
            규칙:
            - 유통기한이 임박한 재료(남은 일수가 적은 재료)를 우선 사용하세요.
            - 목록에 없는 재료는 소금, 후추, 간장, 설탕, 식용유 같은 기본 양념만 쓸 수 있습니다.
            - 조리 도구는 전자레인지, 프라이팬, 냄비 정도만 사용하세요.
            - 모든 내용은 한국어로 작성하세요.
            """;

    private final IngredientService ingredientService;
    private final ClaudeRecipeClient claudeRecipeClient;
    private final RecipeRequestLimiter recipeRequestLimiter;
    private final RecipeRequestLogMapper recipeRequestLogMapper;

    public RecipeRecommendResponse recommend(Long memberId) {
        List<IngredientResponse> ingredients = selectPromptIngredients(memberId);
        recipeRequestLimiter.check(memberId);

        // 호출 전에 기록을 남겨야 동시에 여러 요청이 와도 하루 횟수에 바로 반영된다.
        RecipeRequestLog requestLog = startLog(memberId);
        ClaudeRecipeResult result;
        try {
            result = claudeRecipeClient.requestRecipes(SYSTEM_PROMPT, buildUserPrompt(ingredients));
        } catch (AnthropicException e) {
            log.error("Claude API 호출 실패", e);
            finishLog(requestLog, RecipeRequestStatus.FAILED, 0, 0);
            throw new BusinessException(ErrorCode.AI_ERROR, e);
        }

        RecipeRequestStatus status = result.isCompleted() ? RecipeRequestStatus.SUCCESS : RecipeRequestStatus.FAILED;
        finishLog(requestLog, status, result.inputTokens(), result.outputTokens());
        if (!result.isCompleted()) {
            throw new BusinessException(ErrorCode.AI_ERROR);
        }
        return result.recommendation();
    }

    /**
     * 프롬프트에 넣을 재료를 고른다.
     * 유통기한이 지난 재료는 어차피 쓰지 않으므로 빼고, 임박한 순으로 최대 개수까지만 보낸다.
     * (재료를 아무리 많이 등록해도 입력 토큰이 일정 수준을 넘지 않게 하기 위함)
     */
    private List<IngredientResponse> selectPromptIngredients(Long memberId) {
        List<IngredientResponse> ingredients = ingredientService.getActiveIngredients(memberId);
        if (ingredients.isEmpty()) {
            throw new BusinessException(ErrorCode.NO_INGREDIENTS);
        }
        List<IngredientResponse> usable = ingredients.stream()
                .filter(ingredient -> ingredient.daysLeft() >= 0)
                .limit(RecipePolicy.MAX_PROMPT_INGREDIENTS)
                .toList();
        if (usable.isEmpty()) {
            throw new BusinessException(ErrorCode.NO_USABLE_INGREDIENTS);
        }
        return usable;
    }

    private RecipeRequestLog startLog(Long memberId) {
        RecipeRequestLog requestLog = new RecipeRequestLog();
        requestLog.setMemberId(memberId);
        requestLog.setStatus(RecipeRequestStatus.REQUESTED);
        // 하루 횟수를 셀 때 서버 시간(LocalDate.now())을 기준으로 하므로, 기록 시각도 서버 시간으로 맞춘다.
        requestLog.setCreatedAt(LocalDateTime.now());
        recipeRequestLogMapper.insert(requestLog);
        return requestLog;
    }

    private void finishLog(RecipeRequestLog requestLog, RecipeRequestStatus status,
                           long inputTokens, long outputTokens) {
        recipeRequestLogMapper.updateResult(requestLog.getId(), status, inputTokens, outputTokens);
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
        String daysLeft = ingredient.daysLeft() + "일";
        return "- %s (수량: %s, %s, 남은 일수: %s)".formatted(
                ingredient.name(), quantity, ingredient.storageLabel(), daysLeft);
    }
}
