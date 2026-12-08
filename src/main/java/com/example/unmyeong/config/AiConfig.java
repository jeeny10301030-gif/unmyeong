package com.example.unmyeong.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/** app.ai.* 설정을 AiProperties 로 읽어 들인다 */
@Configuration
@EnableConfigurationProperties(AiProperties.class)
public class AiConfig {
}
