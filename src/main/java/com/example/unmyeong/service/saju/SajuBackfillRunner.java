package com.example.unmyeong.service.saju;

import com.example.unmyeong.service.MemberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 서버가 켜질 때, 사주가 비어 있는 회원(사주 기능 전에 가입한 회원, data.sql의 관리자)을 계산해서 채운다.
 * 이미 채워진 회원은 건드리지 않는다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SajuBackfillRunner implements ApplicationRunner {

    private final MemberService memberService;

    @Override
    public void run(ApplicationArguments args) {
        int filled = memberService.fillMissingSaju();
        if (filled > 0) {
            log.info("사주가 비어 있던 회원 {}명의 사주를 계산해 저장했습니다.", filled);
        }
    }
}
