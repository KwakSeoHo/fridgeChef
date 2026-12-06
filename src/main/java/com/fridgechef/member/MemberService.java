package com.fridgechef.member;

import com.fridgechef.common.exception.BusinessException;
import com.fridgechef.common.exception.ErrorCode;
import com.fridgechef.member.dto.LoginRequest;
import com.fridgechef.member.dto.MemberResponse;
import com.fridgechef.member.dto.SignupRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberMapper memberMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public MemberResponse signup(SignupRequest request) {
        String email = normalizeEmail(request.email());
        if (memberMapper.findByEmail(email, LoginProvider.EMAIL) != null) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        Member member = new Member();
        member.setEmail(email);
        member.setPassword(passwordEncoder.encode(request.password()));
        member.setNickname(request.nickname().trim());
        member.setLoginProvider(LoginProvider.EMAIL);
        memberMapper.insert(member);
        return MemberResponse.from(member);
    }

    @Transactional(readOnly = true)
    public MemberResponse login(LoginRequest request) {
        Member member = memberMapper.findByEmail(normalizeEmail(request.email()), LoginProvider.EMAIL);
        if (member == null || !passwordEncoder.matches(request.password(), member.getPassword())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        return MemberResponse.from(member);
    }

    @Transactional(readOnly = true)
    public MemberResponse getMember(Long memberId) {
        Member member = memberMapper.findById(memberId);
        if (member == null) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        return MemberResponse.from(member);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
