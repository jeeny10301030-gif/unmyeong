package com.example.unmyeong.service;

import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.TarotCard;
import com.example.unmyeong.domain.TarotDraw;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.repository.TarotCardRepository;
import com.example.unmyeong.repository.TarotDrawRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** 하루 1회 규칙과 날짜 경계(한국 시간 0시)를 DB 없이 확인한다 */
class TarotServiceTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final TarotDrawRepository drawRepository = mock(TarotDrawRepository.class);
    private final TarotCardRepository cardRepository = mock(TarotCardRepository.class);
    private final MemberRepository memberRepository = mock(MemberRepository.class);
    private final RandomGenerator random = mock(RandomGenerator.class);
    private final InterpretationService interpretationService = mock(InterpretationService.class);

    private TarotService serviceAt(String kstDateTime) {
        Clock clock = Clock.fixed(LocalDateTime.parse(kstDateTime).atZone(SEOUL).toInstant(), SEOUL);
        return new TarotService(drawRepository, cardRepository, memberRepository, random, clock, interpretationService);
    }

    private List<TarotCard> cards22() {
        List<TarotCard> cards = new ArrayList<>();
        for (int i = 0; i < 22; i++) {
            TarotCard c = mock(TarotCard.class);
            when(c.getNumber()).thenReturn(i);
            cards.add(c);
        }
        return cards;
    }

    @Test
    void 오늘_처음이면_서버가_무작위로_한_장_뽑아_오늘_날짜로_저장() {
        List<TarotCard> cards = cards22();
        when(cardRepository.findAllByOrderByNumberAsc()).thenReturn(cards);
        when(drawRepository.findByMemberIdAndDrawDate(eq(1L), any())).thenReturn(Optional.empty());
        when(memberRepository.getReferenceById(1L)).thenReturn(mock(Member.class));
        when(random.nextInt(22)).thenReturn(17);
        when(random.nextBoolean()).thenReturn(true);
        when(drawRepository.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));

        serviceAt("2026-11-26T23:59:30").drawToday(1L);

        ArgumentCaptor<TarotDraw> saved = ArgumentCaptor.forClass(TarotDraw.class);
        verify(drawRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getCard()).isSameAs(cards.get(17));
        assertThat(saved.getValue().isReversed()).isTrue();
        assertThat(saved.getValue().getDrawDate()).isEqualTo(LocalDate.of(2026, 11, 26));
    }

    @Test
    void 오늘_이미_뽑았으면_새로_뽑지_않는다() {
        TarotDraw existing = mock(TarotDraw.class);
        when(existing.getId()).thenReturn(99L);
        when(drawRepository.findByMemberIdAndDrawDate(1L, LocalDate.of(2026, 11, 26))).thenReturn(Optional.of(existing));

        Long id = serviceAt("2026-11-26T15:00:00").drawToday(1L);

        assertThat(id).isEqualTo(99L);
        verify(drawRepository, never()).saveAndFlush(any());
        verifyNoInteractions(random);
    }

    @Test
    void 자정이_지나면_다음_날로_다시_뽑을_수_있다() {
        // 26일에 뽑은 기록만 있다
        when(drawRepository.findByMemberIdAndDrawDate(1L, LocalDate.of(2026, 11, 26))).thenReturn(Optional.of(mock(TarotDraw.class)));
        when(drawRepository.findByMemberIdAndDrawDate(1L, LocalDate.of(2026, 11, 27))).thenReturn(Optional.empty());
        List<TarotCard> cards = cards22(); // when(...) 안에서 다른 mock을 만들면 Mockito가 헷갈리므로 먼저 만든다
        when(cardRepository.findAllByOrderByNumberAsc()).thenReturn(cards);
        when(memberRepository.getReferenceById(1L)).thenReturn(mock(Member.class));
        when(drawRepository.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));

        serviceAt("2026-11-27T00:00:00").drawToday(1L);

        ArgumentCaptor<TarotDraw> saved = ArgumentCaptor.forClass(TarotDraw.class);
        verify(drawRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getDrawDate()).isEqualTo(LocalDate.of(2026, 11, 27));
    }

    @Test
    void 해석의_첫_문장이_한_줄_메시지() {
        assertThat(TarotService.splitHeadline("희망이 다시 반짝이는 날. 지쳤던 마음이 회복됩니다. 그려 보세요."))
                .containsExactly("희망이 다시 반짝이는 날", "지쳤던 마음이 회복됩니다. 그려 보세요.");
        assertThat(TarotService.splitHeadline("한 문장뿐인 해석."))
                .containsExactly("한 문장뿐인 해석", "");
    }

    private static <T> T eq(T value) {
        return org.mockito.ArgumentMatchers.eq(value);
    }
}
