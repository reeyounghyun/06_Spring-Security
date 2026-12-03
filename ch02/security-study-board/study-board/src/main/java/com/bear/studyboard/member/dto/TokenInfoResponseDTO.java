package com.bear.studyboard.member.dto;

import io.jsonwebtoken.Claims;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class TokenInfoResponseDTO {

    private Long memberId;
    private String email;
    private String role;
    private Date issuedAt;
    private Date expiresAt;

    public static TokenInfoResponseDTO from(Claims claims) {
        return new TokenInfoResponseDTO(
                Long.valueOf(claims.getSubject()),
                claims.get("email", String.class),
                claims.get("role", String.class),
                claims.getIssuedAt(),
                claims.getExpiration()
        );
    }
}
