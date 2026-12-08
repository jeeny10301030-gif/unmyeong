package com.example.unmyeong.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

/** 로그인 폼을 거치지 않고 코드에서 로그인시킬 때 사용 (가입 직후 자동 로그인) */
@Service
@RequiredArgsConstructor
public class LoginSessionService {

    private final LoginMemberDetailsService userDetailsService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public void login(String email, HttpServletRequest request, HttpServletResponse response) {
        UserDetails user = userDetailsService.loadUserByUsername(email);

        // 로그인 전후로 세션 ID를 바꾼다 (세션 고정 공격 방지 — 폼 로그인도 똑같이 한다)
        request.getSession(true);
        request.changeSessionId();

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities()));
        SecurityContextHolder.setContext(context);
        // Spring Security 6부터는 직접 세션에 저장해 줘야 다음 요청에서도 로그인 상태가 유지된다
        securityContextRepository.saveContext(context, request, response);
    }
}
