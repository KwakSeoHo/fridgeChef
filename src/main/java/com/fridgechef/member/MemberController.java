package com.fridgechef.member;

import com.fridgechef.common.constant.SessionConst;
import com.fridgechef.common.response.ApiResponse;
import com.fridgechef.member.dto.LoginRequest;
import com.fridgechef.member.dto.MemberResponse;
import com.fridgechef.member.dto.SignupRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping("/signup")
    public ApiResponse<MemberResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ApiResponse.ok("회원가입이 완료되었습니다.", memberService.signup(request));
    }

    @PostMapping("/login")
    public ApiResponse<MemberResponse> login(@Valid @RequestBody LoginRequest request,
                                             HttpServletRequest httpRequest) {
        MemberResponse member = memberService.login(request);
        startSession(httpRequest, member.id());
        return ApiResponse.ok("로그인되었습니다.", member);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ApiResponse.ok("로그아웃되었습니다.", null);
    }

    @GetMapping("/me")
    public ApiResponse<MemberResponse> me(@SessionAttribute(SessionConst.LOGIN_MEMBER_ID) Long memberId) {
        return ApiResponse.ok(memberService.getMember(memberId));
    }

    private void startSession(HttpServletRequest httpRequest, Long memberId) {
        // 로그인 전 세션을 버리고 새로 만들어 세션 고정 공격을 막는다.
        HttpSession oldSession = httpRequest.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        httpRequest.getSession(true).setAttribute(SessionConst.LOGIN_MEMBER_ID, memberId);
    }
}
