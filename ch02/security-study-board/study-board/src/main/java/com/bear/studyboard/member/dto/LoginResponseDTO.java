package com.bear.studyboard.member.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class LoginResponseDTO {

    private String grantType;
    private String accessToken;
    private long accessTokenExpiresIn;
    private MemberAccountResponseDTO member;

    public static LoginResponseDTO of(String accessToken, long accessTokenExpiresIn, MemberAccountResponseDTO member) {
        return new LoginResponseDTO("Bearer", accessToken, accessTokenExpiresIn, member);
    }
}
