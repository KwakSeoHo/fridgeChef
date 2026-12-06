package com.fridgechef.recipe;

import com.anthropic.errors.AnthropicException;
import com.fridgechef.common.constant.RecipePolicy;
import com.fridgechef.common.exception.BusinessException;
import com.fridgechef.common.exception.ErrorCode;
import com.fridgechef.ingredient.IngredientService;
import com.fridgechef.ingredient.dto.IngredientResponse;
import com.fridgechef.recipe.dto.RecipeRecommendResponse;
import com.fridgechef.recipe.history.RecipeHistoryService;
import com.fridgechef.recipe.history.dto.RecipeHistoryDetailResponse;
import com.fridgechef.recipe.log.RecipeRequestLog;
import com.fridgechef.recipe.log.RecipeRequestLogMapper;
import com.fridgechef.recipe.log.RecipeRequestStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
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
    private final RecipeHistoryService recipeHistoryService;

    /**
     * 레시피를 추천한다.
     * refresh가 false이고 지난번과 재료 조합이 같으면 Claude를 호출하지 않고 저장된 추천을 돌려준다. (비용 0, 횟수 차감 없음)
     * refresh가 true("다른 레시피 받기")이면 이미 받았던 레시피를 빼달라고 하면서 새로 추천받는다.
     */
    public RecipeHistoryDetailResponse recommend(Long memberId, boolean refresh) {
        List<IngredientResponse> ingredients = selectPromptIngredients(memberId);
        String ingredientKey = toIngredientKey(ingredients);
        if (!refresh) {
            Optional<RecipeHistoryDetailResponse> saved =
                    recipeHistoryService.findLatestByIngredientKey(memberId, ingredientKey);
            if (saved.isPresent()) {
                return saved.get();
            }
        }

        recipeRequestLimiter.check(memberId);
        List<String> excludedNames = recipeHistoryService.findPreviousRecipeNames(memberId, ingredientKey);
        RecipeRecommendResponse recommendation = requestToClaude(memberId, buildUserPrompt(ingredients, excludedNames));
        return recipeHistoryService.save(memberId, ingredientKey, toUsedIngredients(ingredients),
                recommendation.recipes());
    }

    /** Claude를 호출하고, 호출 기록(토큰 사용량)을 남긴다. */
    private RecipeRecommendResponse requestToClaude(Long memberId, String userPrompt) {
        // 호출 전에 기록을 남겨야 동시에 여러 요청이 와도 하루 횟수에 바로 반영된다.
        RecipeRequestLog requestLog = startLog(memberId);
        ClaudeRecipeResult result;
        try {
            result = claudeRecipeClient.requestRecipes(SYSTEM_PROMPT, userPrompt);
        } catch (AnthropicException e) {
            log.error("Claude API 호출 실패", e);
            finishLog(requestLog, RecipeRequestStatus.FAILED, 0, 0);
            throw new BusinessException(ErrorCode.AI_ERROR, e);
        }

        RecipeRequestStatus status = result.isCompleted() ? RecipeRequestStatus.SUCCESS : RecipeRequestStatus.FAILED;
        finishLog(requestLog, status, result.inputTokens(), result.outputTokens());
        if (!result.isCompleted() || result.recommendation().recipes().isEmpty()) {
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
    private String buildUserPrompt(List<IngredientResponse> ingredients, List<String> excludedNames) {
        String lines = ingredients.stream()
                .map(this::toPromptLine)
                .collect(Collectors.joining("\n"));
        String prompt = "내 냉장고에 있는 재료 목록입니다.\n" + lines;
        if (excludedNames.isEmpty()) {
            return prompt;
        }
        String excluded = excludedNames.stream()
                .map(name -> "- " + name)
                .collect(Collectors.joining("\n"));
        return prompt + "\n\n아래는 이미 추천받은 요리입니다. 이것과 다른 요리를 추천해주세요.\n" + excluded;
    }

    /**
     * 재료 조합 키: 프롬프트에 넣는 재료 이름을 중복 제거·정렬한 뒤 SHA-256으로 만든 값.
     * 남은 일수(D-Day)는 매일 바뀌므로 넣지 않고 이름만 비교한다. 재료가 하나라도 바뀌면 키가 달라진다.
     */
    private String toIngredientKey(List<IngredientResponse> ingredients) {
        String names = ingredients.stream()
                .map(ingredient -> ingredient.name().trim().toLowerCase())
                .distinct()
                .sorted()
                .collect(Collectors.joining("\n"));
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(names.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256을 사용할 수 없습니다.", e);
        }
    }

    /** 기록 화면에 보여줄 재료 이름 (예: "계란, 두부, 대파") */
    private String toUsedIngredients(List<IngredientResponse> ingredients) {
        return ingredients.stream()
                .map(IngredientResponse::name)
                .collect(Collectors.joining(", "));
    }

    private String toPromptLine(IngredientResponse ingredient) {
        String quantity = ingredient.quantity() == null || ingredient.quantity().isBlank()
                ? "모름" : ingredient.quantity();
        String daysLeft = ingredient.daysLeft() + "일";
        return "- %s (수량: %s, %s, 남은 일수: %s)".formatted(
                ingredient.name(), quantity, ingredient.storageLabel(), daysLeft);
    }
}
