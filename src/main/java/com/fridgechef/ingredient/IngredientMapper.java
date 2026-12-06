package com.fridgechef.ingredient;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IngredientMapper {

    /** 회원의 보관 중(ACTIVE) 식재료를 유통기한이 빠른 순으로 조회 */
    List<Ingredient> findActiveByMemberId(@Param("memberId") Long memberId);

    int countActiveByMemberId(@Param("memberId") Long memberId);

    Ingredient findByIdAndMemberId(@Param("id") Long id, @Param("memberId") Long memberId);

    int insert(Ingredient ingredient);

    int update(Ingredient ingredient);

    /** 상태를 CONSUMED로 바꾸고 소비 시각을 기록 */
    int consume(@Param("id") Long id, @Param("memberId") Long memberId);

    int delete(@Param("id") Long id, @Param("memberId") Long memberId);
}
