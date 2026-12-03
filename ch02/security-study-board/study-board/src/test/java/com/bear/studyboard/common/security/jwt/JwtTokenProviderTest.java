package com.bear.studyboard.common.security.jwt;

import com.bear.studyboard.member.entity.MemberRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static com.bear.studyboard.common.security.jwt.JwtTokenProvider.BEARER_PREFIX;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {

    private static final String SECRET = "오늘 구내식당 메뉴는 뚝배기 설렁탕";
    private static final String OTHER_SECRET = "내일 구내식당 메뉴는 김치찌개와 계란말이";
    private static final Long ONE_HOUR = 3600000L;
    private final JwtTokenProvider jwtTokenProvider = new JwtTokenProvider(SECRET, ONE_HOUR);

    @Test
    void createToken() {
        String token = jwtTokenProvider.createAccessToken(1L, "user@gmail.com", MemberRole.ADMIN);
        System.out.println("token = " + token);
    }

    @Test
    void ValidateToken() {
        String token = jwtTokenProvider.createAccessToken(1L, "user@gmail.com", MemberRole.ADMIN);
        System.out.println("token = " + token);

        Claims claims = jwtTokenProvider.parseClaims(token);

        // 같은 키라서 예외가 발생하지 않을 것으로 예상함.
        assertThat(claims.getSubject()).isEqualTo("1");
        System.out.println("claims.getSubject() = " + claims.getSubject());
        assertThat(claims.get("email", String.class)).isEqualTo("user@gmail.com"); // 이메일을 문자열로 꺼냄
        System.out.println("claims.get(\"email\", String.class) = " + claims.get("email", String.class));
    }

    @Test
    @DisplayName("Payload는 암호화가 아니라 인코딩이다 -> 비밀키 없이 누구든 읽을 수 있다.")
    void payloadEncoding() {
        // 토큰 생성
        String token = jwtTokenProvider.createAccessToken(1L, "user@gmail.com", MemberRole.ADMIN);

        String payloadJson = decode(token.split("\\.")[1]);
        System.out.println("payloadJson = " + payloadJson);
    }

    // base64로 인코딩된 문자열을 다시 디코딩 하는 메서드
    private String decode(String base64Url) {
        return new String(Base64.getUrlDecoder().decode(base64Url), StandardCharsets.UTF_8);
    }

    // JWT에서 Payload는 읽고 수정할 수 있지만 -> 비밀키 없이 올바른 서명을 만들 수는 없다.
    // 원래 서명을 그대로 붙인 위조 토큰은 parseClaims에서 SignatureException이 발생한다.
    @Test
    @DisplayName("PayLoad를 고쳐보기")
    void tamperedToken() {
        // 토큰생성
        String token = jwtTokenProvider.createAccessToken(1L, "user@gmail.com", MemberRole.ADMIN);

        // . 기준으로 나눔 (Header, payload, sign)
        String[] parts = token.split("\\.");

        // 페이로드에 담긴 내용을 변경함
        String tamperedPayload = decode(parts[1]).replace("ROLE_ADMIN", "ROLE_USER");

        // 페이로드를 일부 수정한 새로운 토큰
        String tamperedToken = parts[0] + "." + encode(tamperedPayload) + "." + parts[2]; // 서명은 그대로 사용함

        System.out.println("tamperedPayload = " + tamperedToken);

        Claims claims = jwtTokenProvider.parseClaims(tamperedToken);
        System.out.println("claims = " + claims.getSubject());
    }

    private String encode(String tamperedPayload) {
        // 일반 문자열 -> Base64로 인코딩
        // Payload가 변경되는 것에 따라 올바른 서명으로 다시 생성해야 한다.
        // 올바른 서명?? => Payload가 변경되는 것에 따라서 서버가 계산한 서명이 달라진다. => HMAC(secretKey, Header + "." + Payload)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tamperedPayload.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void otherSecretToken() {
        // 원본과 서명이 다름
        JwtTokenProvider otherTokenProvider = new JwtTokenProvider(OTHER_SECRET, ONE_HOUR);

        // 다른 키로 서명해서 만든 토큰
        String token = otherTokenProvider.createAccessToken(1L, "user@gmail.com", MemberRole.ADMIN);

        // 원래  서명으로만든(키로 만든) 프로바이더를 이용한 검증

        // assertThatThrownBy: AssertJ라는 테스트용 라이브러리의 메서드
        assertThatThrownBy(() -> jwtTokenProvider.parseClaims(token))
                //isInstanceOf : AssertJ의 메서드입니다. 잡힌 예외가 지정한 타입인지 확인
                .isInstanceOf(SignatureException.class);
    }
}