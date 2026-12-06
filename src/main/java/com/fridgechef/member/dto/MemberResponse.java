package com.fridgechef.member.dto;

import com.fridgechef.member.Member;

public record MemberResponse(Long id, String email, String nickname) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getEmail(), member.getNickname());
    }
}
