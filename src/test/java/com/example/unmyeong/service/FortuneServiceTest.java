package com.example.unmyeong.service;

import com.example.unmyeong.config.AiProperties;
import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.FortuneReading;
import com.example.unmyeong.domain.FortuneSection;
import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.Sijin;
import com.example.unmyeong.dto.FortunePageView;
import com.example.unmyeong.dto.FortuneSectionView;
import com.example.unmyeong.repository.FortuneReadingRepository;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.service.fortune.FortuneWriter;
import com.example.unmyeong.service.fortune.FortuneWriter.AiUnavailableException;
import com.example.unmyeong.service.saju.LunarCalendarConverter;
import com.example.unmyeong.service.saju.SajuCalculator;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** 신년운세: 저장·재사용, 항목별 모델, 실패 처리, 동시 요청 중복 방지 (실제 AI·DB 없이) */
class FortuneServiceTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final FortuneReadingRepository readingRepository = mock(FortuneReadingRepository.class);
    private final MemberRepository memberRepository = mock(MemberRepository.class);
    private final FortuneWriter writer = mock(FortuneWriter.class);
    private final AiProperties props = new AiProperties("claude-opus-5-5",
            Map.of("total", "claude-opus-5-5", "study", "claude-haiku-5-5"));
    private final Member member = Member.create("a@test.local", "x", "테스트", Gender.FEMALE,
            CalendarType.SOLAR, LocalDate.of(2004, 8, 15), Sijin.O);

    private FortuneService serviceAt(String kstDateTime) {
        Clock clock = Clock.fixed(LocalDateTime.parse(kstDateTime).atZone(SEOUL).toInstant(), SEOUL);
        return new FortuneService(readingRepository, memberRepository,
                new SajuCalculator(new LunarCalendarConverter()), writer, props, clock);
    }

    @Test
    void 십이월에는_다음_해_그_밖에는_올해() {
        assertThat(serviceAt("2026-12-01T00:00:00").targetYear()).isEqualTo(2027);
        assertThat(serviceAt("2027-01-01T00:00:00").targetYear()).isEqualTo(2027);
        assertThat(serviceAt("2026-11-30T23:59:59").targetYear()).isEqualTo(2026);
    }

    @Test
    void 처음이면_항목별로_정한_모델에_요청하고_저장한다() {
        when(readingRepository.findByMemberIdAndFortuneYearAndSection(1L, 2027, FortuneSection.STUDY)).thenReturn(Optional.empty());
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(writer.write(anyString(), anyString(), anyString())).thenReturn("공부 **꾸준히** 해요.");
        when(readingRepository.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));

        FortuneSectionView view = serviceAt("2026-12-01T10:00:00").generate(1L, FortuneSection.STUDY);

        ArgumentCaptor<String> user = ArgumentCaptor.forClass(String.class);
        verify(writer).write(eq("claude-haiku-5-5"), anyString(), user.capture());
        // 서버가 계산한 사실이 들어가고, 개인 정보는 출생 연도까지만
        assertThat(user.getValue()).contains("甲申 壬申 丙寅 甲午", "2027년 세운(그해의 기둥): 丁未", "출생 연도: 2004년", "학업·시험운",
                        // 십성도 서버가 계산해서 넘긴다
                        "원국 십성 (일간 기준, 지지는 지장간 본기 기준): 년주 甲(편인)·申(편재), 월주 壬(편관)·申(편재), 일주 丙(나)·寅(편인), 시주 甲(편인)·午(겁재)",
                        "2027년 세운 십성: 천간 丁 = 겁재, 지지 未 = 상관")
                .doesNotContain("2004-08-15", "테스트", "a@test.local");

        ArgumentCaptor<FortuneReading> saved = ArgumentCaptor.forClass(FortuneReading.class);
        verify(readingRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getFortuneYear()).isEqualTo(2027);
        assertThat(saved.getValue().getModel()).isEqualTo("claude-haiku-5-5");

        assertThat(view.isReady()).isTrue();
        assertThat(view.getBodyHtml()).isEqualTo("<p>공부 <strong>꾸준히</strong> 해요.</p>");
        assertThat(view.getModelLabel()).isEqualTo("Claude Haiku 5.5");
    }

    @Test
    void 이미_만든_항목은_AI를_다시_부르지_않는다() {
        FortuneReading existing = FortuneReading.create(member, 2027, FortuneSection.LOVE, "claude-opus-5-5", "저장된 글");
        when(readingRepository.findByMemberIdAndFortuneYearAndSection(1L, 2027, FortuneSection.LOVE)).thenReturn(Optional.of(existing));

        FortuneSectionView view = serviceAt("2026-12-01T10:00:00").generate(1L, FortuneSection.LOVE);

        assertThat(view.getBodyHtml()).isEqualTo("<p>저장된 글</p>");
        verifyNoInteractions(writer);
        verify(readingRepository, never()).saveAndFlush(any());
    }

    @Test
    void AI가_실패하면_저장하지_않고_다시_시도_카드() {
        when(readingRepository.findByMemberIdAndFortuneYearAndSection(anyLong(), anyInt(), any())).thenReturn(Optional.empty());
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(writer.write(anyString(), anyString(), anyString())).thenThrow(new AiUnavailableException("키 없음"));

        FortuneSectionView view = serviceAt("2026-12-01T10:00:00").generate(1L, FortuneSection.TOTAL);

        assertThat(view.isFailed()).isTrue();
        assertThat(view.isReady()).isFalse();
        verify(readingRepository, never()).saveAndFlush(any());
    }

    @Test
    void 같은_항목을_동시에_두_번_요청해도_AI는_한_번만_부른다() throws Exception {
        when(readingRepository.findByMemberIdAndFortuneYearAndSection(anyLong(), anyInt(), any())).thenReturn(Optional.empty());
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(readingRepository.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger calls = new AtomicInteger();
        when(writer.write(anyString(), anyString(), anyString())).thenAnswer(inv -> {
            calls.incrementAndGet();
            started.countDown();
            release.await(5, TimeUnit.SECONDS); // AI 가 글을 쓰는 동안 두 번째 요청이 들어온다
            return "한 번만 쓴 글";
        });
        FortuneService service = serviceAt("2026-12-01T10:00:00");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<FortuneSectionView> first = pool.submit(() -> service.generate(1L, FortuneSection.TOTAL));
            assertThat(started.await(5, TimeUnit.SECONDS)).isTrue();
            Future<FortuneSectionView> second = pool.submit(() -> service.generate(1L, FortuneSection.TOTAL));
            Thread.sleep(200); // 두 번째 요청이 기다리기 시작할 시간
            release.countDown();

            assertThat(first.get(5, TimeUnit.SECONDS).getBodyHtml()).isEqualTo("<p>한 번만 쓴 글</p>");
            assertThat(second.get(5, TimeUnit.SECONDS).getBodyHtml()).isEqualTo("<p>한 번만 쓴 글</p>");
        } finally {
            pool.shutdownNow();
        }
        assertThat(calls.get()).isEqualTo(1);
        verify(readingRepository, times(1)).saveAndFlush(any());
    }

    @Test
    void 화면은_저장된_항목은_글로_없는_항목은_쓰는_중으로() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(readingRepository.findByMemberIdAndFortuneYear(1L, 2027)).thenReturn(List.of(
                FortuneReading.create(member, 2027, FortuneSection.TOTAL, "claude-opus-5-5", "총운 글\n\n올해의 한마디: 쌓는 해")));

        FortunePageView page = serviceAt("2026-12-01T10:00:00").page(1L);

        assertThat(page.getYear()).isEqualTo(2027);
        assertThat(page.getYearPillarText()).isEqualTo("丁未(정미)년");
        assertThat(page.getChips()).containsExactly("일간 丙(병화)", "나와 같은 기운의 해", "비어 있던 토(土) 기운을 채워 줌");
        assertThat(page.getSections()).hasSize(6);
        FortuneSectionView total = page.getSections().get(0);
        assertThat(total.getTitle()).isEqualTo("2027년 총운");
        assertThat(total.isReady()).isTrue();
        assertThat(total.getHanmadi()).isEqualTo("쌓는 해");
        assertThat(page.getSections().subList(1, 6)).allMatch(FortuneSectionView::isPending);
        verifyNoInteractions(writer); // 화면을 여는 것만으로는 AI 를 부르지 않는다
    }
}
