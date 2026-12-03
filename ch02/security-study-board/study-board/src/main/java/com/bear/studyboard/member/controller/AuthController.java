package com.bear.studyboard.member.controller;

import com.bear.studyboard.common.dto.ApiResponse;
import com.bear.studyboard.common.error.BusinessException;
import com.bear.studyboard.common.error.ErrorCode;
import com.bear.studyboard.common.security.jwt.JwtTokenProvider;
import com.bear.studyboard.member.dto.LoginMemberRequestDTO;
import com.bear.studyboard.member.dto.LoginResponseDTO;
import com.bear.studyboard.member.dto.TokenInfoResponseDTO;
import com.bear.studyboard.member.service.MemberService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final MemberService memberService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(@RequestBody LoginMemberRequestDTO request) {

        LoginResponseDTO response = memberService.login(request);

        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "비밀번호가 일치합니다.", response));
    }

    /*
    *
    * */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<TokenInfoResponseDTO>> me(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {

        String token = jwtTokenProvider.resolveToken(authorization);
        if (token == null) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN, "Authorization: Bearer {토큰} 헤더가 필요합니다.");
        }

        Claims claims = jwtTokenProvider.parseClaims(token);

        return ResponseEntity.ok(ApiResponse.of(HttpStatus.OK, "유효한 토큰입니다.", TokenInfoResponseDTO.from(claims)));
    }









}
