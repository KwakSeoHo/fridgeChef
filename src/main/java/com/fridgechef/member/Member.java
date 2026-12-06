package com.fridgechef.member;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * MEMBER 테이블 매핑 객체(VO). Controller나 JSP에 직접 노출하지 않는다.
 */
@Getter
@Setter
public class Member {
    private Long id;
    private String email;
    private String password;
    private String nickname;
    private LoginProvider loginProvider;
    private String providerId;
    private LocalDateTime createdAt;
}
