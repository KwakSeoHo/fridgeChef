package com.fridgechef.recipe.log;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * RECIPE_REQUEST_LOG 테이블 매핑 객체(VO). Controller나 JSP에 직접 노출하지 않는다.
 */
@Getter
@Setter
public class RecipeRequestLog {
    private Long id;
    private Long memberId;
    private RecipeRequestStatus status;
    private long inputTokens;
    private long outputTokens;
    private LocalDateTime createdAt;
}
