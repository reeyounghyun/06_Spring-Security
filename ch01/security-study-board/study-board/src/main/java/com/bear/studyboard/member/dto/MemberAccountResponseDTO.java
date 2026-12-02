package com.bear.studyboard.member.dto;


import com.bear.studyboard.member.entity.Member;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString

public class MemberAccountResponseDTO {

    private long id;
    private String email;
    private String nickname;
    private LocalDateTime joinedAt;
    private LocalDateTime withdrawnAt;

    
    public static MemberAccountResponseDTO from(Member member) {

        return new MemberAccountResponseDTO(
                member.getId(),
                member.getEmail(),
                member.getNickname(),
                member.getJoinAt(),
                member.getDrawnAt() == null ? null : member.getDrawnAt());
    }
}
