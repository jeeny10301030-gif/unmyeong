package com.example.unmyeong.service.fortune;

import com.example.unmyeong.config.AiProperties;
import com.example.unmyeong.domain.FortuneSection;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** AI 글 → 화면 HTML 변환과 항목별 모델 설정 */
class FortuneTextTest {

    @Test
    void 문단과_굵게만_태그로_바꾸고_나머지는_이스케이프() {
        FortuneText.Parsed p = FortuneText.parse("첫 문단 **중요**해요.\n\n<script>alert(1)</script> 둘째 & 문단");

        assertThat(p.bodyHtml()).isEqualTo(
                "<p>첫 문단 <strong>중요</strong>해요.</p>"
                        + "<p>&lt;script&gt;alert(1)&lt;/script&gt; 둘째 &amp; 문단</p>");
        assertThat(p.hanmadi()).isNull();
    }

    @Test
    void 올해의_한마디는_본문에서_빼서_따로_준다() {
        FortuneText.Parsed p = FortuneText.parse("본문이에요.\n\n**올해의 한마디:** 단단히 쌓는 해예요.");

        assertThat(p.bodyHtml()).isEqualTo("<p>본문이에요.</p>");
        assertThat(p.hanmadi()).isEqualTo("단단히 쌓는 해예요.");
    }

    @Test
    void 지시를_어기고_넣은_제목과_구분선은_버린다() {
        FortuneText.Parsed p = FortuneText.parse("## 연애운\n본문\n\n---\n\n끝");

        assertThat(p.bodyHtml()).isEqualTo("<p>본문</p><p>끝</p>");
    }

    @Test
    void 모델_ID를_화면_이름으로() {
        assertThat(FortuneText.modelLabel("claude-opus-5-5")).isEqualTo("Claude Opus 5.5");
        assertThat(FortuneText.modelLabel("claude-haiku-5-5")).isEqualTo("Claude Haiku 5.5");
        assertThat(FortuneText.modelLabel("something-else")).isEqualTo("something-else");
    }

    @Test
    void 항목별_모델_설정이_없으면_기본_모델() {
        AiProperties props = new AiProperties("claude-opus-5-5", Map.of("study", "claude-haiku-5-5"));

        assertThat(props.modelFor(FortuneSection.STUDY)).isEqualTo("claude-haiku-5-5");
        assertThat(props.modelFor(FortuneSection.LOVE)).isEqualTo("claude-opus-5-5");
        assertThat(new AiProperties(null, null).modelFor(FortuneSection.TOTAL)).isEqualTo(AiProperties.FALLBACK_MODEL);
    }
}
