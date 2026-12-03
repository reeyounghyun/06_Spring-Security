package com.bear.studyboard.common.security.jwt;

import com.bear.studyboard.common.security.userdetails.CustomUserDetails;
import com.bear.studyboard.member.entity.MemberRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/*
 JWT를 발급하고 검증하는 클래스로 사용
* */
@Component
public class JwtTokenProvider {

    public static final String BEARER_PREFIX = "Bearer "; // Bearer 접두사 (Authorization 헤더에서 토큰 앞에 붙는 값)
    private final long accessTokenExpiration; // 만료 기간
    private final SecretKey secretKey; // 시크릿 키

    // jwt.secret = 32바이트 이상이어야 한다.
    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                            @Value("${jwt.access-token-expiration}") long accessTokenExpiration) {

        // yaml의 Base64 문자열을 바이트로 디코딩한 뒤 HMAC-SHA 비밀키 객체로 생성
        // this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret)); // Base64로 인코딩한 내용으로 작성할 때
        this.secretKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        ); // 일반 문자열로 KEY만들때
        this.accessTokenExpiration = accessTokenExpiration;
    }

    // 토큰 발급 : payload는 누구나 디코딩해서 읽을 수 있으므로 비밀번호 같은 민감한 정보는 넣지 않는다.
    public String createAccessToken(Long memberId, String email, MemberRole role) {

        // 만료 기한
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + accessTokenExpiration);

        return Jwts.builder()
                .header().type("JWT").and()
                .subject(String.valueOf(memberId)) // 등록된 클레임 sub : 토큰의 주인이다.
                .claim("role", "ROLE_" + role.name()) // 비공개 클레임 : 권한 (사용자 정의)
                .claim("email", email) // 이메일 (비공개 클레임)
                .issuedAt(now) // 발급 시간 (등록된 클레임) 미리 지정됨
                .expiration(expiresAt) // 만료 시간 (등록된 클레임) 미리 지정됨
                .signWith(secretKey)
                .compact();
            //  참고 : 여기서의 비공개는  JWT 표준에 정해져 있지 않고 우리 서비스가 직접 정한 이름이라는 뜻입니다.
    }

    // 토큰 검증 + Payload 꺼내기
    // 형식 -> 서명 -> 만료 순서로 확인
    // - MalformedJwtException : 형식이 깨짐
    // - SignatureException : 서명이 맞지 않음
    // - ExpiredJwtException : exp(만료 시간)가 지남
    public Claims parseClaims(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()// JWT 파서 만들기
                .parseSignedClaims(token) // 토큰 검증
                .getPayload(); // Payload에 담긴 Claim들을 모아놓은 Claims 객체 반환
    }

    // 토큰이 들어올 때 "Bearer xxx.yyyy.zzzz" 형식의 문자열로 Authorization 헤더에 담겨서 올 예정이다.
    // 토큰 부분만 꺼내는 메서드
    public String resolveToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            return null;
        }
        return authorizationHeader.substring(BEARER_PREFIX.length()).trim();
    }

    public long getAccessTokenExpiration() { return accessTokenExpiration; }


    /*
    * 토큰을 검증하고 클레임으로 CustomUserDetails 만드는 메서드
    * */
    public CustomUserDetails parseAccessToken(String token) throws JwtException {
        Claims claims = parseClaims(token);

        return new CustomUserDetails(
                Long.valueOf(claims.getSubject()),
                claims.get("email", String.class),
                claims.get("role", String.class)
        );
    }
}
