package com.fridgechef.common.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.resource.ResourceUrlEncodingFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * JSP의 c:url로 만든 정적 파일 주소를 해시가 붙은 주소로 바꿔 준다.
     * (application.yml의 spring.web.resources.chain 설정과 함께 동작)
     */
    @Bean
    public ResourceUrlEncodingFilter resourceUrlEncodingFilter() {
        return new ResourceUrlEncodingFilter();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginCheckInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/", "/login", "/signup",
                        "/api/members/signup", "/api/members/login",
                        "/css/**", "/js/**", "/images/**", "/favicon.ico", "/error");
    }
}
