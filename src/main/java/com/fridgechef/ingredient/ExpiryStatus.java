package com.fridgechef.ingredient;

import com.fridgechef.common.constant.ExpiryPolicy;

/**
 * 유통기한 상태. 화면의 D-Day 배지 색상과 1:1로 대응한다.
 * EXPIRED(회색) / URGENT(빨강) / WARNING(노랑) / SAFE(초록)
 */
public enum ExpiryStatus {
    EXPIRED,
    URGENT,
    WARNING,
    SAFE;

    /**
     * 남은 일수로 상태를 정한다.
     * 오늘이 유통기한 당일(0일)이면 아직 먹을 수 있으므로 만료가 아니라 URGENT로 본다.
     */
    public static ExpiryStatus from(long daysLeft) {
        if (daysLeft < 0) {
            return EXPIRED;
        }
        if (daysLeft <= ExpiryPolicy.URGENT_DAYS) {
            return URGENT;
        }
        if (daysLeft <= ExpiryPolicy.WARNING_DAYS) {
            return WARNING;
        }
        return SAFE;
    }
}
