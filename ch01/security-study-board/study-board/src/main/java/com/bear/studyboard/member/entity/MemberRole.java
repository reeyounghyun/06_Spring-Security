package com.bear.studyboard.member.entity;

/**
 * 회원 역할.
 * DB(members.member_role)에는 'USER', 'ADMIN' 문자열로 저장한다.
 * Spring Security 의 권한 이름(ROLE_USER, ROLE_ADMIN)으로 바꾸는 일은 3·4차시에서 다룬다.
 */
public enum MemberRole {
    USER,
    ADMIN
}
