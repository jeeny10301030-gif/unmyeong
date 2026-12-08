package com.example.unmyeong.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * "오늘"의 기준 시계. 서비스는 LocalDate.now() 대신 LocalDate.now(clock)을 쓴다.
 *  - 서버가 어느 나라에 있든 한국 시간 0시 기준으로 날짜가 바뀐다 (타로 하루 1회, 적중 체크 규칙)
 *  - 테스트에서 날짜를 고정할 수 있다 (Clock.fixed)
 */
@Configuration
public class TimeConfig {

    public static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    @Bean
    public Clock clock() {
        return Clock.system(SEOUL);
    }
}
