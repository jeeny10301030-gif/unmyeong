package com.example.unmyeong.service;

import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.InterpretationCategory;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.saju.Cheongan;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.domain.saju.BranchRelation;
import com.example.unmyeong.domain.saju.SipSeong;
import com.example.unmyeong.dto.TodayFortuneView;
import com.example.unmyeong.service.saju.TodayFortuneRules;
import com.example.unmyeong.service.saju.TodayFortuneRules.Area;
import com.example.unmyeong.dto.MainDashboardView;
import com.example.unmyeong.dto.OhaengView;
import com.example.unmyeong.dto.PillarColumnView;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.service.saju.SajuCalculator;
import com.example.unmyeong.service.saju.SajuReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** 메인(내 사주 대시보드) 화면 데이터 만들기 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    /** 오행 육각형 배경색 (CLAUDE.md 디자인 토큰). 금은 빈칸(테두리)으로 그려서 테두리색만 쓴다 */
    private static final Map<Ohaeng, String> BG_COLOR = Map.of(
            Ohaeng.WOOD, "#5D866C", Ohaeng.FIRE, "#A5533A", Ohaeng.EARTH, "#C2A68C",
            Ohaeng.METAL, "#C2A68C", Ohaeng.WATER, "#4F6E8C");

    /**
     * 기둥 설명 글자색 ("병 · 양화").
     * 토의 탄색(#C2A68C)은 밝은 카드 위 글자로는 너무 흐려서 금색 글자(#7A5F45), 금은 색이 없어서 보조 글자(#5A5C52)
     */
    private static final Map<Ohaeng, String> TEXT_COLOR = Map.of(
            Ohaeng.WOOD, "#5D866C", Ohaeng.FIRE, "#A5533A", Ohaeng.EARTH, "#7A5F45",
            Ohaeng.METAL, "#5A5C52", Ohaeng.WATER, "#4F6E8C");

    private final MemberRepository memberRepository;
    private final InterpretationService interpretationService;
    private final GunghapService gunghapService;
    private final TarotService tarotService;
    private final RecordsService recordsService;
    private final SajuCalculator sajuCalculator;
    private final Clock clock;

    public MainDashboardView getDashboard(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalStateException("로그인한 회원을 찾을 수 없습니다: " + memberId));
        Saju saju = member.getSaju();
        if (saju == null) { // 보통은 가입·서버 시작 때 채워지지만, 혹시 비어 있으면 그 자리에서 계산만 한다
            saju = sajuCalculator.calculate(member.getBirthDate(), member.getCalendarType(), member.getBirthTime());
        }

        LocalDate today = LocalDate.now(clock);
        Pillar todayPillar = sajuCalculator.calculate(today, CalendarType.SOLAR, null).day();
        Cheongan me = saju.dayMaster();

        return MainDashboardView.builder()
                .todayText(today.getYear() + "년 " + today.getMonthValue() + "월 " + today.getDayOfMonth() + "일")
                .todayPillarText(todayPillar.korean() + "(" + todayPillar.hanja() + ")일")
                .dayMasterText(me.getKorean() + me.getOhaeng().getKorean()
                        + "(" + me.getHanja() + me.getOhaeng().getHanja() + ")")
                .typeHanja(me.getHanja())
                .typeName(text(InterpretationCategory.TYPE_NAME, me.name()))
                .typeSummary(text(InterpretationCategory.TYPE_SUMMARY, me.name()))
                .typeColor(TEXT_COLOR.get(me.getOhaeng()))
                .iljinMessage(iljinMessage(saju, todayPillar))
                .todayFortune(todayFortune(saju, todayPillar, member.getGender(), today))
                .letterBadge(saju.hasHour()
                        ? member.getBirthTime().getLabel().substring(0, 2) + " 출생 · 8글자 분석"
                        : "태어난 시 모름 · 6글자 분석")
                .pillarColumns(pillarColumns(saju))
                .ohaeng(ohaengViews(saju))
                .ohaengMessage(ohaengMessage(saju))
                .recentGunghap(gunghapService.recent(memberId).orElse(null))
                .todayTarot(tarotService.today(memberId).orElse(null))
                .recentRecords(recordsService.recent(memberId))
                .build();
    }

    /**
     * 오늘의 운세: 오늘 일진 천간의 십성으로 영역별 문장을 고르고, 별점·행운 요소는 TodayFortuneRules 규칙으로 정한다
     */
    TodayFortuneView todayFortune(Saju saju, Pillar today, Gender gender, LocalDate date) {
        SipSeong sip = TodayFortuneRules.todaySipSeong(saju, today);
        BranchRelation branch = TodayFortuneRules.todayBranch(saju, today);

        List<TodayFortuneView.AreaRow> areas = new ArrayList<>();
        for (Area area : Area.values()) {
            int stars = TodayFortuneRules.stars(area, sip, branch, gender);
            areas.add(TodayFortuneView.AreaRow.builder()
                    .label(area.getLabel())
                    .stars(stars)
                    .starText("★".repeat(stars) + "☆".repeat(5 - stars))
                    .message(text(InterpretationCategory.valueOf("TODAY_" + area.name()), sip.name()))
                    .partnerStar(area == Area.LOVE && TodayFortuneRules.isPartnerStar(sip, gender))
                    .build());
        }

        Ohaeng lucky = TodayFortuneRules.luckyOhaeng(saju, date);
        Cheongan stem = today.stem();
        return TodayFortuneView.builder()
                .basisText("오늘 일진 천간 " + stem.getHanja() + "(" + stem.getKorean() + stem.getOhaeng().getKorean()
                        + ")은 나에게 " + sip.getKorean() + "(" + sip.getHanja() + ")")
                .sipSeongMeaning(sip.getMeaning())
                .areas(areas)
                .branchTip(text(InterpretationCategory.TODAY_BRANCH, branch.name()))
                .luckyColorName(TodayFortuneRules.colorName(lucky))
                .luckyColorHex(TodayFortuneRules.colorHex(lucky))
                .luckyNumber(TodayFortuneRules.number(lucky, date))
                .luckyDirection(TodayFortuneRules.direction(lucky))
                .luckyReason("내 원국에서 가장 약한 " + nameWithHanja(lucky) + " 기운을 채워 주는 쪽")
                .build();
    }

    /** 오늘 일진 한 줄: 빈 오행을 채워 주는 날이면 그 문장, 아니면 일간과의 관계 문장 */
    String iljinMessage(Saju saju, Pillar today) {
        Optional<Ohaeng> filled = SajuReader.filledByToday(saju, today);
        if (filled.isPresent()) {
            return text(InterpretationCategory.ILJIN_FILL, filled.get().name());
        }
        return text(InterpretationCategory.ILJIN_RELATION, SajuReader.relation(saju, today).name());
    }

    /** 오행 문장: 빈 오행 → 강한 오행 → 고른 분포 순서로 하나 고른다 */
    String ohaengMessage(Saju saju) {
        List<Ohaeng> missing = SajuReader.missing(saju);
        if (!missing.isEmpty()) {
            String names = String.join("·", missing.stream().map(DashboardService::nameWithHanja).toList());
            return names + " 기운이 비어 있어요. " + text(InterpretationCategory.OHAENG_MISSING, missing.get(0).name());
        }
        Optional<Ohaeng> strong = SajuReader.strongest(saju);
        if (strong.isPresent()) {
            return nameWithHanja(strong.get()) + " 기운이 강해요. "
                    + text(InterpretationCategory.OHAENG_STRONG, strong.get().name());
        }
        return text(InterpretationCategory.OHAENG_BALANCED, "ALL");
    }

    private static String nameWithHanja(Ohaeng o) {
        return o.getKorean() + "(" + o.getHanja() + ")";
    }

    private String text(InterpretationCategory category, String code) {
        return interpretationService.text(category, code);
    }

    /** 화면 왼쪽부터 시주 · 일주(나) · 월주 · 년주 */
    private List<PillarColumnView> pillarColumns(Saju saju) {
        List<PillarColumnView> columns = new ArrayList<>();
        Cheongan me = saju.dayMaster();
        columns.add(saju.hasHour()
                ? column("시주", saju.hour(), false, me)
                : PillarColumnView.builder().label("시주").me(false).empty(true).build());
        columns.add(column("일주(나)", saju.day(), true, me));
        columns.add(column("월주", saju.month(), false, me));
        columns.add(column("년주", saju.year(), false, me));
        return columns;
    }

    private PillarColumnView column(String label, Pillar p, boolean me, Cheongan dayMaster) {
        return PillarColumnView.builder()
                .label(label).me(me).empty(false)
                .stemHanja(p.stem().getHanja())
                .stemDesc(desc(p.stem().getKorean(), p.stem().isYang(), p.stem().getOhaeng()))
                .stemColor(TEXT_COLOR.get(p.stem().getOhaeng()))
                .branchHanja(p.branch().getHanja())
                .branchDesc(desc(p.branch().getKorean(), p.branch().isYang(), p.branch().getOhaeng()))
                .branchColor(TEXT_COLOR.get(p.branch().getOhaeng()))
                // 십성: 일주(나)의 천간은 일간 자신이라 "나(일간)"
                .stemSipSeong(me ? "나(일간)" : SipSeong.of(dayMaster, p.stem()).getKorean())
                .branchSipSeong(SipSeong.of(dayMaster, p.branch()).getKorean())
                .build();
    }

    /** "무 · 양토" */
    private static String desc(String korean, boolean yang, Ohaeng ohaeng) {
        return korean + " · " + (yang ? "양" : "음") + ohaeng.getKorean();
    }

    private List<OhaengView> ohaengViews(Saju saju) {
        Map<Ohaeng, Integer> counts = saju.ohaengCounts();
        List<OhaengView> views = new ArrayList<>();
        for (Ohaeng o : Ohaeng.values()) {
            views.add(new OhaengView(o.getHanja(), o.getKorean(), counts.get(o), BG_COLOR.get(o), o == Ohaeng.METAL));
        }
        return views;
    }
}
