package com.fridgechef.common.constant;

/**
 * 유통기한 임박 기준 일수. 기준을 바꾸려면 이 값만 수정하면 된다.
 */
public final class ExpiryPolicy {

    /** 남은 일수가 이 값 이하이면 '임박(빨강)' */
    public static final int URGENT_DAYS = 3;

    /** 남은 일수가 이 값 이하이면 '주의(노랑)' */
    public static final int WARNING_DAYS = 7;

    private ExpiryPolicy() {
    }
}
