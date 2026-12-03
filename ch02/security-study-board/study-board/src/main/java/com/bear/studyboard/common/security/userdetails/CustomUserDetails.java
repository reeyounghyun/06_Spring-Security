package com.bear.studyboard.common.security.userdetails;

import com.bear.studyboard.member.entity.Member;
import lombok.Getter;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// 우리 서비스 회원 정보가 담김 == 이것이 기준이 되어 만들어주게 된다
/*Spring Security가 알아듣는 사용자 모양으로 Member를 감싸기
* 엔티티를 그대로 가져오는게 아나라 필요한 값만 작성한다.*/
@Getter
public class CustomUserDetails implements UserDetails {

    // 만들어진 변경되면 안됨
    // member > entity > Member
    private final Long memberId;
    private final String email;
    private final String password;
    private final String role; // MemberEntity에서는 ADMIN, MEMBER
    private final boolean withdrawn;

    // 로그인을 한다면?
    // 아이디 페스워드 확인 뒤 회원정보를 가져온다 => ENTITY형태로
    // 그것을 CustomUserDetails 형태로 변경해주는 것.
    public CustomUserDetails(Member member) {
        this.memberId = member.getId();
        this.email = member.getEmail();
        this.password = member.passwordHash();
        // Spring Security 관례에 맞춰 ROLE_ 를 붙인다.
        this.role = "ROLE_" + member.getMemberRole().name();
        this.withdrawn = member.getDrawnAt() != null;
    }


    // JwtTokenProvider가 토큰에 실제로 무엇을 넣는지 확인
    // 방법은 두 가지가 있다.
    // 1. JWT를 검증하고 검증된 내용으로 MEMBER를 다시 조회
    // 2. JWT에 claim으로 넣어둔 것으로 검증

    // claim으로 검증하는 방법으로 구현해보자
    // JwtAuthenticationFilter가 토큰의 클레임만으로 만드는 사용자
    // DB를 조회하지 않아서 PW가 없음
    public CustomUserDetails(Long memberId, String email, String role) {
        this.memberId = memberId;
        this.email = email;
        this.password = null;
        this.role = role;
        this.withdrawn = false;
    }




    // 사용자의 권한목록
    // 리턴되는 값으로 권환목록 security 인가 설정이 된다.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    // getUsername 이 매소드는 회원 이름인가를 파악하게 된다.
    // security의 username : ID
    // 사용자 한 명을 식별할 수 있는 필드
    @Override
    public String getUsername() {
        return email;
    } // Spring Security 에서의 username은 email로 받아 온 것이다.

    // 비밀번호 비교는 Provider가 이 값(암호화된 비밀번호)으로 한다.
    @Override
    public @Nullable String getPassword() {
        return password;
    }


    // 탈퇴한 회원은 사용할 수 없는 계쩡으로 보게된다.
    // -> 로그인시 disabledException
    @Override
    public boolean isEnabled() {
        // isEnabled는 "사용 가능한 계정인가?"를 묻고, withdrawn은 "탈퇴했는가?"라서 뜻이 반대다.
        // 그래서 !로 뒤집는다. 탈퇴(true) -> 사용 불가(false), 미탈퇴(false) -> 사용 가능(true)
        return !withdrawn;
    }
}
