package com.bear.studyboard.member.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "members")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email; 

    @Column(name = "password_hash", nullable = false)
    @Getter(AccessLevel.NONE) 
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String nickname;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinAt; 

    @Column(name = "withdrawn_at")
    private LocalDateTime drawnAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "member_role", nullable = false, length = 20)
    private MemberRole memberRole;

    
    public Member(String email, String passwordHash, String nickname, LocalDateTime joinAt) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
        this.joinAt = joinAt;
        this.memberRole = MemberRole.USER; // 회원가입으로 만들어지는 회원은 항상 일반 회원이다
    }

    
    public String passwordHash() {
        return passwordHash;
    }

    
    
    public void updateProfile(String email, String nickname) {
        if (email != null) {
            this.email = email;
        }
        if (nickname != null) {
            this.nickname = nickname;
        }
    }
}
