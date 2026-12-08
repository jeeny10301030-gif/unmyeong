package com.example.unmyeong.service;

import com.example.unmyeong.domain.InterpretationCategory;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.TarotCard;
import com.example.unmyeong.domain.TarotDraw;
import com.example.unmyeong.dto.TarotResultView;
import com.example.unmyeong.exception.NotFoundException;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.repository.TarotCardRepository;
import com.example.unmyeong.repository.TarotDrawRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

/**
 * 오늘의 타로 (CLAUDE.md 규칙 1, 2)
 *  - 하루 1회. 날짜는 한국 시간 0시에 바뀐다 (Clock)
 *  - 카드와 방향은 서버가 무작위로 정한다 (화면에서 고른 위치는 결과에 영향 없음 = 섞인 덱에서 한 장 뽑기)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TarotService {

    private static final DateTimeFormatter DRAWN_AT = DateTimeFormatter.ofPattern("M월 d일 HH:mm");
    private static final DateTimeFormatter PREV_DATE = DateTimeFormatter.ofPattern("M월 d일");

    private final TarotDrawRepository tarotDrawRepository;
    private final TarotCardRepository tarotCardRepository;
    private final MemberRepository memberRepository;
    private final RandomGenerator random;
    private final Clock clock;
    private final InterpretationService interpretationService;

    /** 오늘 이미 뽑은 카드 (없으면 빈 값) */
    public Optional<TarotResultView> today(Long memberId) {
        return tarotDrawRepository.findByMemberIdAndDrawDate(memberId, LocalDate.now(clock)).map(this::toView);
    }

    /**
     * 오늘의 카드 뽑기. 이미 뽑았으면 새로 뽑지 않고 그 카드를 돌려준다 (두 번 눌러도 한 장).
     * @return 뽑은(또는 이미 뽑아 둔) 기록 id
     */
    @Transactional
    public Long drawToday(Long memberId) {
        LocalDateTime now = LocalDateTime.now(clock);
        Optional<TarotDraw> existing = tarotDrawRepository.findByMemberIdAndDrawDate(memberId, now.toLocalDate());
        if (existing.isPresent()) {
            return existing.get().getId();
        }

        List<TarotCard> cards = tarotCardRepository.findAllByOrderByNumberAsc();
        if (cards.isEmpty()) {
            throw new IllegalStateException("타로 카드가 등록되어 있지 않습니다 (data.sql 확인)");
        }
        TarotCard card = cards.get(random.nextInt(cards.size()));
        boolean reversed = random.nextBoolean();
        Member member = memberRepository.getReferenceById(memberId);

        try {
            return tarotDrawRepository.saveAndFlush(TarotDraw.create(member, card, reversed, now)).getId();
        } catch (DataIntegrityViolationException e) {
            // 거의 동시에 두 번 눌러 둘 다 위의 확인을 통과한 경우: DB UNIQUE(회원, 날짜)가 두 번째를 막는다
            throw new AlreadyDrawnException();
        }
    }

    /** 저장된 타로 결과 (본인 것만, 아니면 404) */
    public TarotResultView get(Long memberId, Long drawId) {
        return tarotDrawRepository.findByIdAndMemberId(drawId, memberId)
                .map(this::toView)
                .orElseThrow(() -> new NotFoundException("타로 기록이 없습니다: " + drawId));
    }

    TarotResultView toView(TarotDraw draw) {
        TarotCard card = draw.getCard();
        String[] parts = splitHeadline(card.meaning(draw.isReversed()));
        String orientation = draw.isReversed() ? "역방향" : "정방향";
        String[] history = history(draw);
        return TarotResultView.builder()
                .drawId(draw.getId())
                .roman(card.getRoman())
                .name(card.getName())
                .reversed(draw.isReversed())
                .orientation(orientation)
                .headline(parts[0])
                .detail(parts[1])
                .keywords(card.keywordList())
                .imageUrl(card.getDisplayImage())
                .drawnAtText(draw.getDrawnAt().format(DRAWN_AT))
                .cardLabel(card.getRoman() + " " + card.getName() + " 카드, "
                        + (draw.isReversed() ? "역방향이라 뒤집혀 표시됨" : "정방향"))
                .today(draw.getDrawDate().equals(LocalDate.now(clock)))
                .story(text(InterpretationCategory.TAROT_STORY, String.valueOf(card.getNumber())))
                .topics(topics(card, draw.isReversed()))
                .advice(text(InterpretationCategory.TAROT_ADVICE, sideCode(card, draw.isReversed())))
                .historyText(history[0])
                .previousText(history[1])
                .build();
    }

    /** 문장 code: 카드 번호 + 정방향 U / 역방향 R (예: 19_U) */
    static String sideCode(TarotCard card, boolean reversed) {
        return card.getNumber() + (reversed ? "_R" : "_U");
    }

    /** 연애·학업·금전 (문장이 없는 주제는 뺀다) */
    private List<TarotResultView.Topic> topics(TarotCard card, boolean reversed) {
        String code = sideCode(card, reversed);
        List<TarotResultView.Topic> list = new ArrayList<>();
        addTopic(list, "연애", text(InterpretationCategory.TAROT_LOVE, code));
        addTopic(list, "학업", text(InterpretationCategory.TAROT_STUDY, code));
        addTopic(list, "금전", text(InterpretationCategory.TAROT_MONEY, code));
        return list;
    }

    private static void addTopic(List<TarotResultView.Topic> list, String label, String text) {
        if (!text.isBlank()) list.add(TarotResultView.Topic.builder().label(label).text(text).build());
    }

    /**
     * 나와 이 카드의 기록: [몇 번째인지, 지난번 기록(없으면 null)]
     * 지난 결과를 다시 볼 때(/tarot/{id})도 그날 기준으로 센다 (그 뒤에 뽑은 것은 세지 않음)
     */
    String[] history(TarotDraw draw) {
        List<TarotDraw> earlier = tarotDrawRepository
                .findByMemberIdAndCardIdOrderByDrawDateDesc(draw.getMember().getId(), draw.getCard().getId()).stream()
                .filter(d -> d.getDrawDate().isBefore(draw.getDrawDate()))
                .toList();
        if (earlier.isEmpty()) {
            return new String[]{"처음 만난 카드예요", null};
        }
        TarotDraw prev = earlier.get(0); // 최근부터라 첫 번째가 바로 지난번
        String check = prev.getHitResult() == null ? "체크 안 함" : prev.getHitResult().getLabel();
        return new String[]{
                "이 카드는 이번이 " + (earlier.size() + 1) + "번째예요",
                "지난번 " + prev.getDrawDate().format(PREV_DATE) + " · " + (prev.isReversed() ? "역방향" : "정방향")
                        + " · 적중 체크: " + check};
    }

    private String text(InterpretationCategory category, String code) {
        String s = interpretationService.text(category, code);
        return s == null ? "" : s;
    }

    /**
     * 해석 문장을 [첫 문장, 나머지]로 나눈다. 첫 문장 끝의 마침표는 뺀다.
     * 예) "희망이 다시 반짝이는 날. 지쳤던 마음이 …" → ["희망이 다시 반짝이는 날", "지쳤던 마음이 …"]
     */
    static String[] splitHeadline(String meaning) {
        String text = meaning == null ? "" : meaning.trim();
        int end = text.indexOf(". ");
        if (end < 0) {
            return new String[]{stripPeriod(text), ""};
        }
        return new String[]{text.substring(0, end), text.substring(end + 2).trim()};
    }

    private static String stripPeriod(String s) {
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }

    /** 같은 날 두 번째 뽑기 (동시에 두 번 눌렀을 때만 생긴다) */
    public static class AlreadyDrawnException extends RuntimeException {
        public AlreadyDrawnException() {
            super("오늘의 카드는 이미 뽑았어요.");
        }
    }
}
