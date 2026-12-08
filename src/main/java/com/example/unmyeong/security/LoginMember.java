package com.example.unmyeong.security;

import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.Role;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 로그인한 회원 정보 (세션에 저장된다).
 * Controller에서 @AuthenticationPrincipal LoginMember login 으로 꺼내 쓴다.
 * 엔티티(Member)를 통째로 세션에 넣지 않고 필요한 값만 복사해 둔다.
 */
@Getter
public class LoginMember implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final String name;
    private final Role role;

    public LoginMember(Member member) {
        this.id = member.getId();
        this.email = member.getEmail();
        this.password = member.getPassword();
        this.name = member.getName();
        this.role = member.getRole();
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    /** Spring Security 권한 이름: ROLE_USER / ROLE_ADMIN */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    /** 로그인 아이디 = 이메일 */
    @Override
    public String getUsername() {
        return email;
    }
}
