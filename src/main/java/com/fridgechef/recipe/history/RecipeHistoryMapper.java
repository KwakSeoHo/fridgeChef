package com.fridgechef.recipe.history;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RecipeHistoryMapper {

    int insertRecommendation(RecipeRecommendation recommendation);

    int insertItem(RecipeItem item);

    /** 최근 추천 기록 목록 (레시피 포함). limit개까지 */
    List<RecipeRecommendation> findRecentByMemberId(@Param("memberId") Long memberId, @Param("limit") int limit);

    RecipeRecommendation findByIdAndMemberId(@Param("id") Long id, @Param("memberId") Long memberId);

    List<RecipeItem> findItemsByRecommendationId(@Param("recommendationId") Long recommendationId);

    /** 본인 추천에 속한 레시피 1개 (없거나 다른 회원 것이면 null) */
    RecipeItem findItemByIdAndMemberId(@Param("itemId") Long itemId, @Param("memberId") Long memberId);

    List<RecipeItem> findFavoriteItemsByMemberId(@Param("memberId") Long memberId);

    /** 같은 재료 조합으로 받은 가장 최근 추천의 ID (없으면 null) */
    Long findLatestIdByIngredientKey(@Param("memberId") Long memberId, @Param("ingredientKey") String ingredientKey);

    /** 같은 재료 조합으로 이미 받았던 레시피 이름들 (최근 것부터 limit개) */
    List<String> findRecipeNamesByIngredientKey(@Param("memberId") Long memberId,
                                                @Param("ingredientKey") String ingredientKey,
                                                @Param("limit") int limit);

    /** favorite: 즐겨찾기 1, 해제 0 */
    int updateFavorite(@Param("itemId") Long itemId, @Param("memberId") Long memberId,
                       @Param("favorite") int favorite);

    int deleteByIdAndMemberId(@Param("id") Long id, @Param("memberId") Long memberId);
}
