package com.example.unmyeong.config;

import com.samskivert.mustache.Mustache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Mustache 설정.
 * 기본 설정은 {{값}}이 null이면 오류를 낸다. 폼을 처음 열 때처럼 빈 값이 자연스러운 경우가 많아서
 * null은 빈 글자로 출력한다. (변수 이름 오타처럼 "아예 없는 값"은 지금처럼 오류가 나서 바로 알 수 있다)
 */
@Configuration
public class MustacheConfig {

    @Bean
    public Mustache.Compiler mustacheCompiler(Mustache.TemplateLoader mustacheTemplateLoader) {
        return Mustache.compiler()
                .withLoader(mustacheTemplateLoader)
                .nullValue("")
                // {{#글자}} … {{/글자}} 에서 빈 글자("")는 "없음"으로 본다 (예: 자세한 해석이 없으면 문단을 숨김)
                .emptyStringIsFalse(true);
    }
}
