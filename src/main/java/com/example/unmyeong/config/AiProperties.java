package com.example.unmyeong.config;

import com.example.unmyeong.domain.FortuneSection;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

/**
 * AI 풀이 설정 (application.properties 의 app.ai.*)
 *
 * app.ai.default-model=claude-opus-5-5     항목별 설정이 없을 때 쓰는 모델
 * app.ai.model.total=claude-opus-5-5       항목별 모델 (키는 FortuneSection.key)
 * app.ai.model.study=claude-haiku-5-5
 *
 * API 키는 여기에 쓰지 않는다. 환경 변수 ANTHROPIC_API_KEY 에서 읽는다.
 */
@ConfigurationProperties("app.ai")
public record AiProperties(String defaultModel, Map<String, String> model) {

    public static final String FALLBACK_MODEL = "claude-opus-5-5";

    public AiProperties {
        if (defaultModel == null || defaultModel.isBlank()) defaultModel = FALLBACK_MODEL;
        model = model == null ? Map.of() : Map.copyOf(model);
    }

    /** 이 항목에 쓸 모델 ID */
    public String modelFor(FortuneSection section) {
        String id = model.get(section.getKey());
        return id == null || id.isBlank() ? defaultModel : id.trim();
    }
}
