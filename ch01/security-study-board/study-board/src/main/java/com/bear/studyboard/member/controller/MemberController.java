package com.bear.studyboard.member.controller;

import com.bear.studyboard.common.dto.ApiResponse;
import com.bear.studyboard.member.dto.MemberAccountResponseDTO;
import com.bear.studyboard.member.dto.RegisterMemberRequestDTO;
import com.bear.studyboard.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;


    
    @PostMapping
    public ResponseEntity<ApiResponse<MemberAccountResponseDTO>> register(
            @RequestBody RegisterMemberRequestDTO request
            ) {

        MemberAccountResponseDTO member = memberService.register(request);
        HttpStatus status = HttpStatus.CREATED;

        ApiResponse<MemberAccountResponseDTO> sampel = ApiResponse.of(status, "회원 등록 성공!!", member);

        return ResponseEntity.status(status)
                .body(sampel);
    }

}
