package com.example.unmyeong.security;

import com.example.unmyeong.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 로그인할 때 Spring Security가 호출한다. 이메일로 회원을 찾아 LoginMember로 돌려준다.
 * 비밀번호 비교는 Spring Security가 PasswordEncoder(BCrypt)로 알아서 한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoginMemberDetailsService implements UserDetailsService {

    private final MemberRepository memberRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 가입할 때처럼 공백 제거 + 소문자로 맞춰서 찾는다
        String normalized = email == null ? "" : email.trim().toLowerCase();
        return memberRepository.findByEmail(normalized)
                .map(LoginMember::new)
                // 메시지는 화면에 그대로 나가지 않는다 (이메일이 있는지 없는지 알려 주지 않기 위해 같은 오류로 처리됨)
                .orElseThrow(() -> new UsernameNotFoundException("회원을 찾을 수 없습니다: " + normalized));
    }
}
