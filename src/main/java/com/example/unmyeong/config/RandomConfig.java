package com.example.unmyeong.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.SecureRandom;
import java.util.random.RandomGenerator;

/**
 * 타로 카드·방향을 고르는 난수.
 * 빈(Bean)으로 두면 테스트에서 정해진 값을 내는 난수로 바꿔 끼울 수 있다.
 */
@Configuration
public class RandomConfig {

    @Bean
    public RandomGenerator randomGenerator() {
        return new SecureRandom(); // 예측하기 어려운 난수 (결과를 미리 알 수 없게)
    }
}
