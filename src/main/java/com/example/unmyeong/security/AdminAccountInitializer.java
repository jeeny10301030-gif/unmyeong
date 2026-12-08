package com.example.unmyeong.security;

import com.example.unmyeong.domain.Member;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.service.saju.SajuCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 서버가 켜질 때 관리자 계정이 없으면 만든다.
 *  - 이메일·비밀번호는 설정값 app.admin.email / app.admin.password
 *    (h2 프로필: 개발용 값, mysql 프로필: 환경 변수 ADMIN_EMAIL / ADMIN_PASSWORD)
 *  - 비밀번호가 비어 있으면 만들지 않는다 (MySQL 에서 환경 변수를 안 정했을 때)
 *  - 이미 있으면 건드리지 않는다 (비밀번호를 바꿔도 덮어쓰지 않음)
 * 예전에는 data.sql 에 암호화된 비밀번호를 적어 두었지만, 운영 DB 에 고정 비밀번호가 들어가지 않도록 옮겼다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminAccountInitializer implements ApplicationRunner {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final SajuCalculator sajuCalculator;

    @Value("${app.admin.email}")
    private String email;

    @Value("${app.admin.password:}")
    private String password;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String normalized = email.trim().toLowerCase();
        if (memberRepository.existsByEmail(normalized)) {
            return;
        }
        if (password == null || password.isBlank()) {
            log.warn("관리자 계정({})이 없고 app.admin.password 도 비어 있어 만들지 않았습니다. "
                    + "MySQL 이라면 환경 변수 ADMIN_PASSWORD 를 정하고 다시 켜 주세요.", normalized);
            return;
        }
        Member admin = Member.createAdmin(normalized, passwordEncoder.encode(password));
        admin.applySaju(admin.getBirthDate(), sajuCalculator.calculate(admin.getBirthDate(), admin.getCalendarType(), null));
        memberRepository.save(admin);
        log.info("관리자 계정을 만들었습니다: {}", normalized);
    }
}
