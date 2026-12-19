package com.fridgechef.recipe.history;

import com.fridgechef.common.constant.RecipePolicy;
import com.fridgechef.common.exception.BusinessException;
import com.fridgechef.common.exception.ErrorCode;
import com.fridgechef.recipe.dto.RecipeResponse;
import com.fridgechef.recipe.history.dto.RecipeHistoryDetailResponse;
import com.fridgechef.recipe.history.dto.RecipeHistorySummaryResponse;
import com.fridgechef.recipe.history.dto.SavedRecipeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RecipeHistoryService {

    /** 재료 목록, 조리 순서를 DB에 저장할 때 한 줄에 하나씩 넣는 구분자 */
    private static final String LINE_SEPARATOR = "\n";

    private final RecipeHistoryMapper recipeHistoryMapper;

    /** Claude가 추천한 레시피들을 기록으로 저장하고, 저장된 상세를 돌려준다. */
    @Transactional
    public RecipeHistoryDetailResponse save(Long memberId, String ingredientKey, String usedIngredients,
                                            List<RecipeResponse> recipes) {
        RecipeRecommendation recommendation = new RecipeRecommendation();
        recommendation.setMemberId(memberId);
        recommendation.setIngredientKey(ingredientKey);
        recommendation.setUsedIngredients(usedIngredients);
        // DB 기본값(SYSTIMESTAMP)은 DB 서버 시간대(UTC 등)를 따르므로 화면에 시간이 어긋나 보인다.
        // 화면과 같은 기준이 되도록 애플리케이션 서버 시간으로 저장한다.
        recommendation.setCreatedAt(LocalDateTime.now());
        recipeHistoryMapper.insertRecommendation(recommendation);

        for (int i = 0; i < recipes.size(); i++) {
            recipeHistoryMapper.insertItem(toItem(recommendation.getId(), i, recipes.get(i)));
        }
        return getDetail(memberId, recommendation.getId(), false);
    }

    /** 같은 재료 조합으로 받았던 가장 최근 추천 (없으면 비어 있음) */
    @Transactional(readOnly = true)
    public Optional<RecipeHistoryDetailResponse> findLatestByIngredientKey(Long memberId, String ingredientKey) {
        Long latestId = recipeHistoryMapper.findLatestIdByIngredientKey(memberId, ingredientKey);
        if (latestId == null) {
            return Optional.empty();
        }
        return Optional.of(getDetail(memberId, latestId, true));
    }

    @Transactional(readOnly = true)
    public List<String> findPreviousRecipeNames(Long memberId, String ingredientKey) {
        return recipeHistoryMapper.findRecipeNamesByIngredientKey(
                memberId, ingredientKey, RecipePolicy.MAX_EXCLUDED_RECIPE_NAMES);
    }

    @Transactional(readOnly = true)
    public List<RecipeHistorySummaryResponse> getHistory(Long memberId) {
        return recipeHistoryMapper.findRecentByMemberId(memberId, RecipePolicy.HISTORY_LIST_SIZE).stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public RecipeHistoryDetailResponse getDetail(Long memberId, Long recommendationId) {
        return getDetail(memberId, recommendationId, false);
    }

    @Transactional(readOnly = true)
    public List<SavedRecipeResponse> getFavorites(Long memberId) {
        return recipeHistoryMapper.findFavoriteItemsByMemberId(memberId).stream()
                .map(this::toSavedRecipe)
                .toList();
    }

    /** 본인 추천에 속한 레시피 1개. 장보기에 재료를 담을 때 쓴다 */
    @Transactional(readOnly = true)
    public SavedRecipeResponse getRecipe(Long memberId, Long itemId) {
        RecipeItem item = recipeHistoryMapper.findItemByIdAndMemberId(itemId, memberId);
        if (item == null) {
            throw new BusinessException(ErrorCode.RECIPE_NOT_FOUND);
        }
        return toSavedRecipe(item);
    }

    @Transactional
    public void updateFavorite(Long memberId, Long itemId, boolean favorite) {
        if (recipeHistoryMapper.updateFavorite(itemId, memberId, favorite ? 1 : 0) == 0) {
            throw new BusinessException(ErrorCode.RECIPE_NOT_FOUND);
        }
    }

    @Transactional
    public void delete(Long memberId, Long recommendationId) {
        if (recipeHistoryMapper.deleteByIdAndMemberId(recommendationId, memberId) == 0) {
            throw new BusinessException(ErrorCode.RECIPE_HISTORY_NOT_FOUND);
        }
    }

    private RecipeHistoryDetailResponse getDetail(Long memberId, Long recommendationId, boolean reused) {
        RecipeRecommendation recommendation = recipeHistoryMapper.findByIdAndMemberId(recommendationId, memberId);
        if (recommendation == null) {
            throw new BusinessException(ErrorCode.RECIPE_HISTORY_NOT_FOUND);
        }
        List<SavedRecipeResponse> recipes = recipeHistoryMapper.findItemsByRecommendationId(recommendationId)
                .stream()
                .map(this::toSavedRecipe)
                .toList();
        return new RecipeHistoryDetailResponse(recommendation.getId(), recommendation.getCreatedAt(),
                recommendation.getUsedIngredients(), recipes, reused);
    }

    private RecipeItem toItem(Long recommendationId, int sortOrder, RecipeResponse recipe) {
        RecipeItem item = new RecipeItem();
        item.setRecommendationId(recommendationId);
        item.setSortOrder(sortOrder);
        item.setName(recipe.name());
        item.setCookingMinutes(recipe.cookingMinutes());
        item.setIngredients(joinLines(recipe.ingredients()));
        item.setSteps(joinLines(recipe.steps()));
        return item;
    }

    private RecipeHistorySummaryResponse toSummary(RecipeRecommendation recommendation) {
        List<String> names = recommendation.getItems().stream().map(RecipeItem::getName).toList();
        boolean hasFavorite = recommendation.getItems().stream().anyMatch(RecipeItem::isFavorite);
        return new RecipeHistorySummaryResponse(recommendation.getId(), recommendation.getCreatedAt(),
                recommendation.getUsedIngredients(), names, hasFavorite);
    }

    private SavedRecipeResponse toSavedRecipe(RecipeItem item) {
        return new SavedRecipeResponse(item.getId(), item.getName(), item.getCookingMinutes(),
                splitLines(item.getIngredients()), splitLines(item.getSteps()), item.isFavorite());
    }

    /** 한 항목 안에 줄바꿈이 있으면 저장 후 여러 줄로 쪼개지므로, 공백으로 바꿔서 저장한다. */
    private String joinLines(List<String> lines) {
        return String.join(LINE_SEPARATOR, lines.stream()
                .map(line -> line.replace("\r", " ").replace("\n", " ").trim())
                .toList());
    }

    private List<String> splitLines(String text) {
        return Arrays.stream(text.split(LINE_SEPARATOR))
                .filter(line -> !line.isBlank())
                .toList();
    }
}
