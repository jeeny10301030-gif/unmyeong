package com.example.unmyeong.service;

import com.example.unmyeong.config.AiProperties;
import com.example.unmyeong.domain.FortuneReading;
import com.example.unmyeong.domain.FortuneSection;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.saju.Cheongan;
import com.example.unmyeong.domain.saju.IljinRelation;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.dto.FortunePageView;
import com.example.unmyeong.dto.FortuneSectionView;
import com.example.unmyeong.repository.FortuneReadingRepository;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.service.fortune.FortunePrompt;
import com.example.unmyeong.service.fortune.FortuneText;
import com.example.unmyeong.service.fortune.FortuneWriter;
import com.example.unmyeong.service.fortune.FortuneWriter.AiUnavailableException;
import com.example.unmyeong.service.saju.SajuCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 신년운세 (AI 풀이).
 *
 * 흐름
 *  1. 화면(page): 저장된 항목은 바로 보여 주고, 없는 항목은 "쓰는 중" 카드로 내려보낸다.
 *  2. 화면의 스크립트가 없는 항목마다 POST /fortune/{항목} 을 동시에 보낸다 → generate()
 *  3. generate(): 서버가 사주를 계산 → 항목별로 정한 모델에 요청 → 저장 → 카드 HTML 돌려줌
 *
 * 비용·안전
 *  - (회원, 해, 항목)마다 한 번만 만들고 저장한다. 다시 들어와도 AI 를 부르지 않는다.
 *  - 같은 항목을 동시에 두 번 요청해도(새로고침 연타) AI 호출은 한 번만 한다 (inFlight).
 *  - AI 호출 중(30~60초)에는 DB 트랜잭션을 잡고 있지 않는다.
 *  - 실패하면 저장하지 않고 "다시 시도" 카드를 보여 준다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FortuneService {

    private final FortuneReadingRepository readingRepository;
    private final MemberRepository memberRepository;
    private final SajuCalculator sajuCalculator;
    private final FortuneWriter writer;
    private final AiProperties aiProperties;
    private final Clock clock;

    /** 지금 만드는 중인 항목 ("회원:해:항목" → 결과). 서버 한 대 기준의 중복 방지 */
    private final Map<String, CompletableFuture<FortuneReading>> inFlight = new ConcurrentHashMap<>();

    /**
     * 어느 해의 운세를 보여 줄지: 12월이면 다음 해(신년운세), 그 밖에는 올해.
     * (사주의 해는 입춘에 바뀌지만, 신년운세는 달력 기준으로 묶어 보여 준다)
     */
    public int targetYear() {
        LocalDate today = LocalDate.now(clock);
        return today.getMonthValue() == 12 ? today.getYear() + 1 : today.getYear();
    }

    public FortunePageView page(Long memberId) {
        Member member = findMember(memberId);
        int year = targetYear();
        Saju saju = sajuOf(member);
        Pillar yearPillar = SajuCalculator.yearPillar(year);

        Map<FortuneSection, FortuneReading> saved = readingRepository.findByMemberIdAndFortuneYear(memberId, year)
                .stream().collect(Collectors.toMap(FortuneReading::getSection, Function.identity()));

        List<FortuneSectionView> sections = new ArrayList<>();
        for (FortuneSection section : FortuneSection.values()) {
            FortuneReading reading = saved.get(section);
            sections.add(reading != null ? readyView(reading) : pendingView(section, year));
        }

        return FortunePageView.builder()
                .year(year)
                .name(member.getName())
                .yearPillarText(yearPillar.hanja() + "(" + yearPillar.korean() + ")년")
                .yearOhaeng(FortunePrompt.yearOhaeng(yearPillar))
                .chips(chips(saju, yearPillar))
                .sections(sections)
                .build();
    }

    /**
     * 한 항목 만들기 (이미 있으면 저장된 것).
     * 트랜잭션 없이 실행한다: AI 를 기다리는 동안 DB 연결을 붙잡지 않도록. 저장은 repository 가 따로 짧게 처리한다.
     */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public FortuneSectionView generate(Long memberId, FortuneSection section) {
        int year = targetYear();
        Optional<FortuneReading> existing = readingRepository.findByMemberIdAndFortuneYearAndSection(memberId, year, section);
        if (existing.isPresent()) {
            return readyView(existing.get());
        }

        String key = memberId + ":" + year + ":" + section;
        CompletableFuture<FortuneReading> mine = new CompletableFuture<>();
        CompletableFuture<FortuneReading> running = inFlight.putIfAbsent(key, mine);
        if (running != null) { // 다른 요청이 이미 만드는 중 → 그 결과를 같이 기다린다
            try {
                return readyView(running.join());
            } catch (CompletionException e) {
                return failedView(section, year);
            }
        }

        try {
            FortuneReading reading = createReading(memberId, year, section);
            mine.complete(reading);
            return readyView(reading);
        } catch (AiUnavailableException e) {
            mine.completeExceptionally(e);
            return failedView(section, year);
        } catch (RuntimeException e) {
            mine.completeExceptionally(e);
            throw e;
        } finally {
            inFlight.remove(key, mine);
        }
    }

    private FortuneReading createReading(Long memberId, int year, FortuneSection section) {
        Member member = findMember(memberId);
        Saju saju = sajuOf(member);
        LocalDate solarBirth = member.getSolarBirthDate() != null ? member.getSolarBirthDate() : member.getBirthDate();
        String facts = FortunePrompt.facts(saju, member.getGender(), solarBirth.getYear(), member.getBirthTime(), year);

        String model = aiProperties.modelFor(section);
        String text = writer.write(model, FortunePrompt.SYSTEM, FortunePrompt.userMessage(facts, section, year));

        try {
            return readingRepository.saveAndFlush(FortuneReading.create(member, year, section, model, text));
        } catch (DataIntegrityViolationException e) {
            // 서버가 여러 대이거나 아주 드물게 동시에 저장된 경우: 먼저 저장된 것을 쓴다
            return readingRepository.findByMemberIdAndFortuneYearAndSection(memberId, year, section).orElseThrow(() -> e);
        }
    }

    // ===== 화면 조각 =====

    private FortuneSectionView readyView(FortuneReading reading) {
        FortuneText.Parsed parsed = FortuneText.parse(reading.getContent());
        FortuneSection section = reading.getSection();
        return base(section, reading.getFortuneYear())
                .ready(true)
                .bodyHtml(parsed.bodyHtml())
                .hanmadi(parsed.hanmadi())
                .modelLabel(FortuneText.modelLabel(reading.getModel()))
                .build();
    }

    private FortuneSectionView pendingView(FortuneSection section, int year) {
        return base(section, year).pending(true)
                .modelLabel(FortuneText.modelLabel(aiProperties.modelFor(section))).build();
    }

    private FortuneSectionView failedView(FortuneSection section, int year) {
        return base(section, year).failed(true)
                .modelLabel(FortuneText.modelLabel(aiProperties.modelFor(section))).build();
    }

    private static FortuneSectionView.FortuneSectionViewBuilder base(FortuneSection section, int year) {
        return FortuneSectionView.builder()
                .key(section.getKey())
                .title(section.title(year))
                .symbol(section.getSymbol())
                .wide(section == FortuneSection.TOTAL);
    }

    /** 화면 위쪽 요약 칩 */
    private static List<String> chips(Saju saju, Pillar yearPillar) {
        Cheongan me = saju.dayMaster();
        List<String> chips = new ArrayList<>();
        chips.add("일간 " + me.getHanja() + "(" + me.getKorean() + me.getOhaeng().getKorean() + ")");
        chips.add(switch (IljinRelation.of(yearPillar.stem().getOhaeng(), me.getOhaeng())) {
            case SAME -> "나와 같은 기운의 해";
            case RESOURCE -> "나를 도와주는 기운의 해";
            case OUTPUT -> "내 힘을 펼쳐 보이는 해";
            case WEALTH -> "성과를 챙기는 해";
            case OFFICER -> "책임과 평가가 커지는 해";
        });
        List<Ohaeng> filled = FortunePrompt.filledByYear(saju, yearPillar);
        if (!filled.isEmpty()) {
            chips.add("비어 있던 " + filled.stream().map(o -> o.getKorean() + "(" + o.getHanja() + ")")
                    .collect(Collectors.joining("·")) + " 기운을 채워 줌");
        }
        return chips;
    }

    private Member findMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalStateException("로그인한 회원을 찾을 수 없습니다: " + memberId));
    }

    /** 저장된 사주 (혹시 비어 있으면 그 자리에서 계산만) */
    private Saju sajuOf(Member member) {
        Saju saju = member.getSaju();
        return saju != null ? saju
                : sajuCalculator.calculate(member.getBirthDate(), member.getCalendarType(), member.getBirthTime());
    }
}
