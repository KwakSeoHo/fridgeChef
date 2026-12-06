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

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class MemberService {

    /** BCrypt는 비밀번호를 72바이트까지만 처리할 수 있다. (한글은 1글자 3바이트) */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final MemberMapper memberMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public MemberResponse signup(SignupRequest request) {
        if (isPasswordTooLong(request.password())) {
            throw new BusinessException(ErrorCode.PASSWORD_TOO_LONG);
        }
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
        // 72바이트를 넘는 비밀번호로는 가입할 수 없으므로 비교할 필요 없이 실패 처리
        if (isPasswordTooLong(request.password())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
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

    private boolean isPasswordTooLong(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
