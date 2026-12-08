package com.example.unmyeong.service.fortune;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.StopReason;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Claude API(공식 Java SDK)로 풀이를 쓴다.
 *  - API 키: 환경 변수 ANTHROPIC_API_KEY (코드·설정 파일에는 쓰지 않는다)
 *  - 키가 없으면 서버는 그대로 뜨고, 신년운세 화면에서만 "지금은 만들 수 없어요" 안내가 나온다
 *  - effort=medium: Opus 5.5 는 항상 생각(thinking)을 하고, effort 로 깊이를 정한다
 */
@Slf4j
@Component
public class ClaudeFortuneWriter implements FortuneWriter {

    /** 생각 토큰 + 본문(600자 내외)을 넉넉히 담는 상한. 넘치면 글이 잘려서 실패로 본다 */
    private static final long MAX_TOKENS = 8000L;

    /** 키가 없으면 null */
    private final AnthropicClient client;

    public ClaudeFortuneWriter() {
        String key = System.getenv("ANTHROPIC_API_KEY");
        if (key == null || key.isBlank()) {
            log.warn("환경 변수 ANTHROPIC_API_KEY 가 없어 AI 풀이를 만들 수 없습니다 (신년운세 화면에 안내가 표시됩니다)");
            this.client = null;
        } else {
            this.client = AnthropicOkHttpClient.fromEnv(); // 네트워크 오류·과부하는 SDK 가 기본 2번 다시 시도한다
        }
    }

    @Override
    public String write(String model, String system, String user) {
        if (client == null) {
            throw new AiUnavailableException("ANTHROPIC_API_KEY 가 설정되지 않았습니다");
        }
        Message response;
        try {
            response = client.messages().create(MessageCreateParams.builder()
                    .model(model)
                    .maxTokens(MAX_TOKENS)
                    .system(system)
                    .outputConfig(OutputConfig.builder().effort(OutputConfig.Effort.MEDIUM).build())
                    .addUserMessage(user)
                    .build());
        } catch (RuntimeException e) { // 인증 실패, 크레딧 부족, 네트워크, 과부하 등 (SDK 예외는 모두 RuntimeException)
            log.warn("AI 풀이 요청 실패 (모델 {}): {}", model, e.toString());
            throw new AiUnavailableException("AI 요청 실패: " + e.getClass().getSimpleName(), e);
        }

        StopReason stop = response.stopReason().orElse(null);
        if (!StopReason.END_TURN.equals(stop)) { // 거절(refusal)이거나 max_tokens 로 잘린 글은 저장하지 않는다
            log.warn("AI 풀이가 정상 종료되지 않음 (모델 {}, 끝난 이유 {})", model, stop);
            throw new AiUnavailableException("AI 풀이가 완성되지 않았습니다: " + stop);
        }

        String text = response.content().stream()
                .flatMap(block -> block.text().stream())
                .map(t -> t.text())
                .collect(Collectors.joining("\n"))
                .strip();
        if (text.isEmpty()) {
            throw new AiUnavailableException("AI 가 빈 글을 돌려주었습니다");
        }
        log.info("AI 풀이 완료 (모델 {}, 입력 {} / 출력 {} 토큰)", model,
                response.usage().inputTokens(), response.usage().outputTokens());
        return text;
    }
}
