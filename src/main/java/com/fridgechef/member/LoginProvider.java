package com.fridgechef.member;

/**
 * 로그인 방식. MVP는 EMAIL만 사용하고, 소셜 로그인은 나중에 추가한다.
 */
public enum LoginProvider {
    EMAIL,
    KAKAO,
    GOOGLE
}
