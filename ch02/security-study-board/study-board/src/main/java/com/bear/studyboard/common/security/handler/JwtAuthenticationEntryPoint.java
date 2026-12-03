package com.bear.studyboard.common.security.handler;

import com.bear.studyboard.common.dto.ApiResponse;
import com.bear.studyboard.common.error.ErrorCode;
import com.bear.studyboard.common.error.ErrorResponseDTO;
import com.bear.studyboard.common.security.jwt.JwtAuthenticationFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/*
* 인증이 필요한 주소에 인증 없이 왔을 경우
* - 예외가 발생했을때 마지막 지점 => 여기서 응답
*  (인증 예외가 발생했을 때 마지막으로 호출되는 곳: 여기서 직접 401 응답을 만들어 보낸다)
*
*
* 인증이 필요한 주소에 인증 정보 없이 요청이 오면(인증단계의 필터에서 예외가 발생하면)
* (토큰 없음/만료/위조) Spring Security(ExceptionTranslationFilter)가 AuthenticationEntryPoint를를 호출하는데, SecurityConfig에 등록한 우리가 만든 JwtAuthenticationEntryPoint가 이를 처리해준다.
* */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    // Java객체를 JSON으로 변환시킬 수 있는 Jackson클래스
    private final ObjectMapper objectMapper; // 객체를 문자열로 변환


    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        // JwtAuthenticationFilter에서 토큰 검증 실패 시 request에 담아둔 에러 정보(EXPIRED_TOKEN / INVALID_TOKEN)를 꺼낸다
        Object jwtError = request.getAttribute(JwtAuthenticationFilter.JWT_ERROR_ATTRIBUTE);

        // jwtError에 담겨있는 값이 ErrorCode이면 code변수로 변환해 사용하고
        // 코드: jwtError instanceof ErrorCode code ?

        // 아니면 기본값으로 UNAUTHORIZED를 사용한다.
        // 코드 : ErrorCode.UNAUTHORIZED;
        ErrorCode errorCode = jwtError instanceof ErrorCode code ? code : ErrorCode.UNAUTHORIZED;


        String detail = switch (errorCode) {
            case EXPIRED_TOKEN -> "토큰이 만료되었습니다. 다시 로그인해주세요";
            case INVALID_TOKEN -> "토큰이 위조되었거나 형식이 잘못되었습니다.";
            default -> "Authorization: Bearer {accessToken} 헤더를 보내주세요";
        };

        ApiResponse<ErrorResponseDTO> body = ApiResponse.of(
                errorCode.getHttpStatus(), errorCode.getMessage(), ErrorResponseDTO.of(errorCode, detail));

        response.setStatus(errorCode.getHttpStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // 객체를 문자열JSON로 변환시켜 작성함.
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
