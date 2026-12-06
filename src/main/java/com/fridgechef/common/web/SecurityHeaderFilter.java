package com.fridgechef.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 모든 응답에 기본 보안 헤더를 붙인다.
 */
@Component
public class SecurityHeaderFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 다른 사이트가 우리 화면을 iframe에 넣어 클릭을 유도하는 것(클릭재킹)을 막는다.
        response.setHeader("X-Frame-Options", "SAMEORIGIN");
        // 브라우저가 파일 형식을 추측해서 스크립트로 실행하는 것을 막는다.
        response.setHeader("X-Content-Type-Options", "nosniff");
        // 다른 사이트로 이동할 때 주소 전체(경로, 파라미터)가 전달되지 않게 한다.
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        filterChain.doFilter(request, response);
    }
}
