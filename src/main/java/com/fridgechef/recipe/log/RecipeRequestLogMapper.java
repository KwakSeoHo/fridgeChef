package com.fridgechef.recipe.log;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

@Mapper
public interface RecipeRequestLogMapper {

    int insert(RecipeRequestLog log);

    int updateResult(@Param("id") Long id,
                     @Param("status") RecipeRequestStatus status,
                     @Param("inputTokens") long inputTokens,
                     @Param("outputTokens") long outputTokens);

    /** since 이후 회원의 호출 횟수 (실패도 비용이 들 수 있으므로 상태와 관계없이 센다) */
    int countByMemberSince(@Param("memberId") Long memberId, @Param("since") LocalDateTime since);

    /** since 이후 서비스 전체 호출 횟수 */
    int countAllSince(@Param("since") LocalDateTime since);
}
