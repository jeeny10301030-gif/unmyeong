package com.example.unmyeong.service;

import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.HitResult;
import com.example.unmyeong.domain.InterpretationCategory;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.TarotCard;
import com.example.unmyeong.domain.TarotDraw;
import com.example.unmyeong.dto.TarotResultView;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.repository.TarotCardRepository;
import com.example.unmyeong.repository.TarotDrawRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.random.RandomGenerator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/** 타로 결과 보충: 카드 이야기·주제별 해석·조언 문장 고르기, 나와 이 카드의 기록 */
class TarotResultExtrasTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final TarotDrawRepository drawRepository = mock(TarotDrawRepository.class);
    private final InterpretationService interpretationService = mock(InterpretationService.class);
    private final TarotService service = new TarotService(drawRepository, mock(TarotCardRepository.class),
            mock(MemberRepository.class), mock(RandomGenerator.class),
            Clock.fixed(LocalDateTime.of(2026, 12, 2, 10, 0).atZone(SEOUL).toInstant(), SEOUL), interpretationService);

    private final Member member = member();
    private final TarotCard sun = card(19L, 19);

    @Test
    void 카드_번호와_방향으로_문장을_고른다() {
        when(interpretationService.text(any(), anyString())).thenAnswer(inv -> inv.getArgument(0) + ":" + inv.getArgument(1));
        TarotDraw today = draw(100L, sun, true, LocalDate.of(2026, 12, 2), null);
        when(drawRepository.findByMemberIdAndCardIdOrderByDrawDateDesc(1L, 19L)).thenReturn(List.of(today));

        TarotResultView v = service.toView(today);

        assertThat(v.getStory()).isEqualTo("TAROT_STORY:19");
        assertThat(v.getTopics()).extracting(TarotResultView.Topic::getLabel).containsExactly("연애", "학업", "금전");
        assertThat(v.getTopics()).extracting(TarotResultView.Topic::getText)
                .containsExactly("TAROT_LOVE:19_R", "TAROT_STUDY:19_R", "TAROT_MONEY:19_R");
        assertThat(v.getAdvice()).isEqualTo("TAROT_ADVICE:19_R");
        assertThat(v.getHistoryText()).isEqualTo("처음 만난 카드예요");
        assertThat(v.getPreviousText()).isNull();
    }

    @Test
    void 문장이_없는_카드는_보충_구역이_비어_있다() {
        when(interpretationService.text(any(), anyString())).thenReturn("");
        TarotCard added = card(30L, 22); // 관리자가 추가한 카드
        TarotDraw today = draw(101L, added, false, LocalDate.of(2026, 12, 2), null);
        when(drawRepository.findByMemberIdAndCardIdOrderByDrawDateDesc(1L, 30L)).thenReturn(List.of(today));

        TarotResultView v = service.toView(today);

        assertThat(v.getStory()).isEmpty();
        assertThat(v.getTopics()).isEmpty();
        assertThat(v.getAdvice()).isEmpty();
    }

    @Test
    void 같은_카드를_전에_뽑았으면_몇_번째인지와_지난번_기록() {
        when(interpretationService.text(any(), anyString())).thenReturn("");
        TarotDraw today = draw(103L, sun, false, LocalDate.of(2026, 12, 2), null);
        TarotDraw nov20 = draw(102L, sun, true, LocalDate.of(2026, 11, 20), HitResult.HIT);
        TarotDraw nov3 = draw(101L, sun, false, LocalDate.of(2026, 11, 3), null);
        when(drawRepository.findByMemberIdAndCardIdOrderByDrawDateDesc(1L, 19L)).thenReturn(List.of(today, nov20, nov3));

        TarotResultView v = service.toView(today);

        assertThat(v.getHistoryText()).isEqualTo("이 카드는 이번이 3번째예요");
        assertThat(v.getPreviousText()).isEqualTo("지난번 11월 20일 · 역방향 · 적중 체크: 맞았다");

        // 지난 결과(11/20)를 다시 열면 그날 기준: 2번째, 지난번 = 11/3 (체크 안 함)
        TarotResultView past = service.toView(nov20);
        assertThat(past.getHistoryText()).isEqualTo("이 카드는 이번이 2번째예요");
        assertThat(past.getPreviousText()).isEqualTo("지난번 11월 3일 · 정방향 · 적중 체크: 체크 안 함");
    }

    @Test
    void data_sql_에_22장_보충_문장이_모두_있다() throws Exception {
        String sql = Files.readString(Path.of("src/main/resources/data.sql"), StandardCharsets.UTF_8);
        for (int n = 0; n <= TarotCard.LAST_DEFAULT_IMAGE_NUMBER; n++) {
            assertThat(sql).as("이야기 " + n).contains("('TAROT_STORY', '" + n + "',");
            for (String cat : List.of("TAROT_LOVE", "TAROT_STUDY", "TAROT_MONEY", "TAROT_ADVICE")) {
                for (String side : List.of("_U", "_R")) {
                    assertThat(sql).as(cat + " " + n + side).containsPattern("\\('" + cat + "',\\s*'" + n + side + "',");
                }
            }
        }
        // 카테고리 이름이 enum 과 같은지
        assertThat(InterpretationCategory.valueOf("TAROT_ADVICE")).isNotNull();
    }

    private static Member member() {
        Member m = Member.create("me@test.local", "x", "나", Gender.FEMALE, CalendarType.SOLAR, LocalDate.of(2004, 8, 15), null);
        ReflectionTestUtils.setField(m, "id", 1L);
        return m;
    }

    private static TarotCard card(long id, int number) {
        TarotCard c = TarotCard.create(number, "카드", "기쁨, 성공", "첫 문장. 나머지", "역 첫 문장. 나머지");
        ReflectionTestUtils.setField(c, "id", id);
        return c;
    }

    private TarotDraw draw(long id, TarotCard card, boolean reversed, LocalDate date, HitResult hit) {
        TarotDraw d = TarotDraw.create(member, card, reversed, date.atTime(9, 0));
        ReflectionTestUtils.setField(d, "id", id);
        ReflectionTestUtils.setField(d, "hitResult", hit);
        return d;
    }
}
