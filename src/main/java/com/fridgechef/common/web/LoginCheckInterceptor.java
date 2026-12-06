package com.fridgechef.common.web;

import com.fridgechef.common.constant.SessionConst;
import com.fridgechef.common.exception.BusinessException;
import com.fridgechef.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 로그인하지 않은 요청을 막는다.
 * - API 요청(/api/**): 401 공통 응답 (GlobalExceptionHandler가 처리)
 * - 화면 요청: 로그인 화면으로 이동
 */
public class LoginCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (isLoggedIn(request)) {
            return true;
        }
        if (request.getRequestURI().startsWith("/api/")) {
            throw new BusinessException(ErrorCode.LOGIN_REQUIRED);
        }
        response.sendRedirect("/login");
        return false;
    }

    private boolean isLoggedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute(SessionConst.LOGIN_MEMBER_ID) != null;
    }
}
