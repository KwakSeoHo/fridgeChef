package com.fridgechef.recipe;

import com.fridgechef.common.constant.RecipePolicy;
import com.fridgechef.common.exception.BusinessException;
import com.fridgechef.common.exception.ErrorCode;
import com.fridgechef.recipe.log.RecipeRequestLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 레시피 추천(Claude API 호출) 횟수를 제한해서 비정상적인 토큰 비용을 막는다.
 * 1) 회원별 요청 간격: 서버 메모리 기준 (서버를 여러 대로 늘리면 Redis 같은 공용 저장소로 옮겨야 함)
 * 2) 회원별·전체 하루 횟수: DB 호출 기록(recipe_request_log) 기준
 */
@Component
@RequiredArgsConstructor
public class RecipeRequestLimiter {

    private static final Duration MIN_INTERVAL = Duration.ofSeconds(RecipePolicy.MIN_REQUEST_INTERVAL_SECONDS);

    private final RecipeRequestLogMapper recipeRequestLogMapper;
    private final Map<Long, Instant> lastRequestTimes = new ConcurrentHashMap<>();

    public void check(Long memberId) {
        checkInterval(memberId);
        checkDailyLimits(memberId);
    }

    /** 마지막 요청 후 기준 시간이 지나지 않았으면 예외를 던지고, 지났으면 이번 요청 시각을 기록한다. */
    private synchronized void checkInterval(Long memberId) {
        Instant now = Instant.now();
        Instant last = lastRequestTimes.get(memberId);
        if (last != null && now.isBefore(last.plus(MIN_INTERVAL))) {
            throw new BusinessException(ErrorCode.TOO_MANY_RECIPE_REQUESTS);
        }
        lastRequestTimes.put(memberId, now);
    }

    private void checkDailyLimits(Long memberId) {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        if (recipeRequestLogMapper.countAllSince(todayStart) >= RecipePolicy.DAILY_LIMIT_TOTAL) {
            throw new BusinessException(ErrorCode.SERVICE_RECIPE_LIMIT_EXCEEDED);
        }
        if (recipeRequestLogMapper.countByMemberSince(memberId, todayStart) >= RecipePolicy.DAILY_LIMIT_PER_MEMBER) {
            throw new BusinessException(ErrorCode.DAILY_RECIPE_LIMIT_EXCEEDED);
        }
    }
}
