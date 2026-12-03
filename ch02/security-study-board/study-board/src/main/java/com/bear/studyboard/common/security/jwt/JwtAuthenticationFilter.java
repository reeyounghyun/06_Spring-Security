package com.bear.studyboard.common.security.jwt;


import com.bear.studyboard.common.error.ErrorCode;
import com.bear.studyboard.common.security.userdetails.CustomUserDetails;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import io.jsonwebtoken.ExpiredJwtException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

/*
* JwtAuthenticationFilter
* - 이 요청을 보낸 사람이 누구인지만 알려준다.
* - Http 요청 헤더의 Authorization 토큰을 검증해서, 인증된 사용자를 SecurityContextHolder에 넣는 역할
* */


// OncePerRequestFilter : 스프링에서 하나의 HTTP 요청당 필터가 한 번만 실행되도록 보장하는 추상 클래스
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // 토큰이 잘못된걸 전달할때 사용할 request객체의 속성 이름
    public static final String JWT_ERROR_ATTRIBUTE = "jwtError";

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // bearer가 붙은 상태 (요청 헤더(Authorization)에서 토큰을 꺼내온다)
        String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);

        // JWT만 추출 : jwtTokenProvider.resolveToken()으로 "Bearer "를 떼고 JWT만 추출 (없거나 형식이 틀리면 null)
        String token = jwtTokenProvider.resolveToken(bearerToken);

        // 조건문으로 확인해보자
        // 토큰이 있으면 동작할 내용
        if (token != null) {
           try {
                // 토큰의 클레임으로 CustomUserDetails 만들기
                CustomUserDetails user = jwtTokenProvider.parseAccessToken(token);

                // 인증 후 토큰
                UsernamePasswordAuthenticationToken authentication =
                        UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities());

                // 인증정보 넣기
                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);

                // SecurityContextHolder: 지금 이 요청을 보낸 사람이 누구인지"를 보관해 두는 Spring Security의 전역 보관 장소
               // setContext는 가져오는 게 아니라 넣는(등록하는) 것
               SecurityContextHolder.setContext(context);

            } catch (ExpiredJwtException exception) {
               // 토큰이 만료되었을 때
                request.setAttribute(JWT_ERROR_ATTRIBUTE, ErrorCode.EXPIRED_TOKEN);
            } catch (JwtException | IllegalArgumentException exception) {
               // 토큰이 유효하지 않을때
                request.setAttribute(JWT_ERROR_ATTRIBUTE, ErrorCode.INVALID_TOKEN);
            }

        }

        // 없으면
        // 다음 필터로 전달할 것이다.
        filterChain.doFilter(request, response);
    }
}
