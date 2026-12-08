package com.example.unmyeong.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 보안 설정 (CLAUDE.md 정해진 규칙 7번)
 *  - 비로그인: 로그인·가입·정적 리소스만 허용. 나머지는 로그인 화면으로 보낸 뒤, 로그인하면 원래 화면으로 복귀
 *  - /admin/** : ROLE_ADMIN만. ROLE_USER가 들어오면 403 안내 화면(templates/error/403.mustache)
 *
 * 로그인 회원 조회: security/LoginMemberDetailsService
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 로그인 없이 볼 수 있는 곳
                        .requestMatchers("/login", "/signup").permitAll()
                        // 정적 리소스 (카드 이미지 등은 static/images 아래에 둔다)
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                        // 오류 화면: 막아 두면 403/404 안내 대신 로그인 화면으로 튕긴다
                        .requestMatchers("/error", "/error/**").permitAll()
                        // TODO(MySQL 전환 때 제거): 개발용 H2 콘솔
                        .requestMatchers("/h2-console/**").permitAll()
                        // 관리자
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // 나머지는 로그인 필요
                        .anyRequest().authenticated())

                .formLogin(form -> form
                        .loginPage("/login")              // GET  /login → 우리 로그인 화면 (MemberController)
                        .loginProcessingUrl("/login")     // POST /login → Spring Security가 처리
                        .usernameParameter("email")
                        .passwordParameter("password")
                        // 원래 가려던 화면이 있으면 거기로, 없으면 메인으로 (true를 주지 않아야 복귀가 된다)
                        .defaultSuccessUrl("/")
                        .failureUrl("/login?error"))

                .logout(logout -> logout
                        .logoutUrl("/logout")             // POST만 허용 (CSRF 토큰 필요)
                        .logoutSuccessUrl("/login?logout"))

                // H2 콘솔은 POST 요청에 CSRF 토큰을 보내지 않으므로 콘솔 경로만 CSRF 검사에서 뺀다
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**"))
                // H2 콘솔은 iframe(frame)으로 화면을 그리므로 같은 출처의 frame은 허용
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    /** 비밀번호 암호화 (BCrypt). 가입할 때 encode, 로그인할 때 matches로 비교한다. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
