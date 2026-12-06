package com.fridgechef.recipe;

import com.fridgechef.common.constant.RecipePolicy;
import com.fridgechef.common.exception.BusinessException;
import com.fridgechef.common.exception.ErrorCode;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 회원별 레시피 추천 요청 간격을 제한한다. (버튼 연타로 Claude API 비용이 나가는 것을 막기 위함)
 * 서버 메모리에 저장하므로 서버를 여러 대로 늘리면 Redis 같은 공용 저장소로 옮겨야 한다.
 */
@Component
public class RecipeRequestLimiter {

    private static final Duration MIN_INTERVAL = Duration.ofSeconds(RecipePolicy.MIN_REQUEST_INTERVAL_SECONDS);

    private final Map<Long, Instant> lastRequestTimes = new ConcurrentHashMap<>();

    /** 마지막 요청 후 기준 시간이 지나지 않았으면 예외를 던지고, 지났으면 이번 요청 시각을 기록한다. */
    public synchronized void checkAndRecord(Long memberId) {
        Instant now = Instant.now();
        Instant last = lastRequestTimes.get(memberId);
        if (last != null && now.isBefore(last.plus(MIN_INTERVAL))) {
            throw new BusinessException(ErrorCode.TOO_MANY_RECIPE_REQUESTS);
        }
        lastRequestTimes.put(memberId, now);
    }
}
