package com.example.unmyeong.service;

import com.example.unmyeong.domain.Gunghap;
import com.example.unmyeong.domain.GroupRecord;
import com.example.unmyeong.domain.HitResult;
import com.example.unmyeong.domain.InterpretationCategory;
import com.example.unmyeong.domain.TarotDraw;
import com.example.unmyeong.dto.RecentRecordView;
import com.example.unmyeong.dto.RecordItemView;
import com.example.unmyeong.dto.RecordsPageView;
import com.example.unmyeong.exception.NotFoundException;
import com.example.unmyeong.repository.GroupRecordRepository;
import com.example.unmyeong.repository.GunghapRepository;
import com.example.unmyeong.repository.TarotDrawRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 기록 화면 (CLAUDE.md 규칙 3, 5)
 *  - 타로: 뽑으면 자동으로 기록. 적중 체크는 다음 날 0시부터, 체크 후 변경 가능
 *  - 궁합·그룹 궁합: "기록에 저장"을 누른 것만
 *  - 적중률 = 맞았다 ÷ 체크한 카드 수 (보통은 분모에만 포함)
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecordsService {

    public static final int PAGE_SIZE = 10;
    public static final List<String> TYPES = List.of("all", "tarot", "gunghap", "group", "unchecked");

    private static final DateTimeFormatter MONTH_VALUE = DateTimeFormatter.ofPattern("yyyy-MM");

    // 적중 결과 색 (디자인 시안의 막대·띠 색)
    private static final Map<HitResult, String> BAND_COLOR = Map.of(
            HitResult.HIT, "#8FB59B", HitResult.SO_SO, "#C2A68C", HitResult.MISS, "#C98A72");
    private static final Map<HitResult, String> PILL_STYLE = Map.of(
            HitResult.HIT, "color: #FFFFFF; background: #4A6E57",
            HitResult.SO_SO, "color: #2F3D34; background: #C2A68C",
            HitResult.MISS, "color: #FFFFFF; background: #A5533A");

    private final TarotDrawRepository tarotDrawRepository;
    private final GunghapRepository gunghapRepository;
    private final GroupRecordRepository groupRecordRepository;
    private final InterpretationService interpretationService;
    private final Clock clock;

    /** 기록 한 칸 + 정렬 기준 시각 */
    private record Entry(LocalDateTime at, LocalDate date, RecordItemView view, boolean uncheckedTarot) {
    }

    public RecordsPageView getPage(Long memberId, YearMonth month, String type, int page) {
        LocalDate today = LocalDate.now(clock);
        String t = TYPES.contains(type) ? type : "all";

        // 이 달의 타로 (적중률·이번 달 카드는 필터와 상관없이 이 달 전체로 계산)
        List<TarotDraw> draws = tarotDrawRepository.findByMemberIdAndDrawDateBetweenOrderByDrawDateDesc(
                memberId, month.atDay(1), month.atEndOfMonth());
        List<Gunghap> gunghaps = gunghapRepository
                .findByMemberIdAndSavedToRecordsTrueAndCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDescIdDesc(
                        memberId, month.atDay(1).atStartOfDay(), month.plusMonths(1).atDay(1).atStartOfDay());

        List<Entry> entries = new ArrayList<>();
        if (t.equals("all") || t.equals("tarot") || t.equals("unchecked")) {
            for (TarotDraw d : draws) {
                boolean unchecked = d.canCheck(today) && d.getHitResult() == null;
                if (t.equals("unchecked") && !unchecked) continue;
                entries.add(new Entry(d.getDrawnAt(), d.getDrawDate(), tarotItem(d, today), unchecked));
            }
        }
        if (t.equals("all") || t.equals("gunghap")) {
            for (Gunghap g : gunghaps) {
                entries.add(new Entry(g.getCreatedAt(), g.getCreatedAt().toLocalDate(), gunghapItem(g), false));
            }
        }
        if (t.equals("all") || t.equals("group")) {
            for (GroupRecord r : groupRecordRepository.findByMemberIdAndSavedAtGreaterThanEqualAndSavedAtLessThanOrderBySavedAtDesc(
                    memberId, month.atDay(1).atStartOfDay(), month.plusMonths(1).atDay(1).atStartOfDay())) {
                entries.add(new Entry(r.getSavedAt(), r.getSavedAt().toLocalDate(), groupItem(r), false));
            }
        }
        entries.sort(Comparator.comparing(Entry::at).reversed());

        // 페이지 나누기 (한 페이지 10개)
        int totalPages = Math.max(1, (entries.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int current = Math.min(Math.max(page, 1), totalPages);
        List<Entry> pageEntries = entries.subList(
                Math.min((current - 1) * PAGE_SIZE, entries.size()),
                Math.min(current * PAGE_SIZE, entries.size()));

        String monthValue = month.format(MONTH_VALUE);
        return RecordsPageView.builder()
                .groups(groupByDate(pageEntries, today))
                .empty(entries.isEmpty())
                .emptyMessage(emptyMessage(t))
                .filters(filters(monthValue, t))
                .monthOptions(monthOptions(memberId, month))
                .pages(pages(monthValue, t, current, totalPages))
                .prevUrl(current > 1 ? url(monthValue, t, current - 1) : null)
                .nextUrl(current < totalPages ? url(monthValue, t, current + 1) : null)
                .hasPages(totalPages > 1)
                .month(monthValue)
                .type(t)
                .page(current)
                .hitRate(hitRate(month, draws))
                .monthCards(monthCards(draws))
                .build();
    }

    /** 적중 체크 / 변경 (본인 것만, 뽑은 다음 날부터) */
    @Transactional
    public void check(Long memberId, Long drawId, HitResult result) {
        TarotDraw draw = tarotDrawRepository.findByIdAndMemberId(drawId, memberId)
                .orElseThrow(() -> new NotFoundException("타로 기록이 없습니다: " + drawId));
        draw.check(result, LocalDateTime.now(clock)); // 당일이면 HitCheckNotAllowedException
    }

    /** 궁합을 기록에서 빼기 (결과는 남는다) */
    @Transactional
    public void removeGunghap(Long memberId, Long gunghapId) {
        gunghapRepository.findByIdAndMemberId(gunghapId, memberId)
                .orElseThrow(() -> new NotFoundException("궁합 기록이 없습니다: " + gunghapId))
                .removeFromRecords();
    }

    /** 메인 "최근 기록" 3개 */
    public List<RecentRecordView> recent(Long memberId) {
        List<Map.Entry<LocalDateTime, RecentRecordView>> list = new ArrayList<>();
        for (TarotDraw d : tarotDrawRepository.findTop3ByMemberIdOrderByDrawDateDesc(memberId)) {
            list.add(Map.entry(d.getDrawnAt(), new RecentRecordView(
                    "타로 · " + d.getCard().getRoman() + " " + d.getCard().getName() + (d.isReversed() ? " (역)" : " (정)"),
                    shortDate(d.getDrawDate()), "#4A6E57", "/tarot/" + d.getId())));
        }
        for (Gunghap g : gunghapRepository.findTop3ByMemberIdAndSavedToRecordsTrueOrderByCreatedAtDescIdDesc(memberId)) {
            list.add(Map.entry(g.getCreatedAt(), new RecentRecordView(
                    "궁합 · " + g.getPartnerName(), shortDate(g.getCreatedAt().toLocalDate()), "#C2A68C", "/gunghap/" + g.getId())));
        }
        for (GroupRecord r : groupRecordRepository.findTop3ByMemberIdOrderBySavedAtDesc(memberId)) {
            list.add(Map.entry(r.getSavedAt(), new RecentRecordView(
                    "그룹 궁합 · " + r.getGroup().getName(), shortDate(r.getSavedAt().toLocalDate()), "#2F3D34", "/group/" + r.getGroup().getId())));
        }
        list.sort(Map.Entry.<LocalDateTime, RecentRecordView>comparingByKey().reversed());
        return list.stream().limit(3).map(Map.Entry::getValue).toList();
    }

    // ===== 적중률 =====

    /** 적중률 = 맞았다 ÷ 체크한 카드 수 (보통은 분모에만 포함). 체크한 카드가 없으면 "-" */
    static RecordsPageView.HitRate hitRate(YearMonth month, List<TarotDraw> draws) {
        int hit = 0, soSo = 0, miss = 0;
        for (TarotDraw d : draws) {
            if (d.getHitResult() == null) continue;
            switch (d.getHitResult()) {
                case HIT -> hit++;
                case SO_SO -> soSo++;
                case MISS -> miss++;
            }
        }
        int checked = hit + soSo + miss;
        return RecordsPageView.HitRate.builder()
                .monthLabel(month.getMonthValue() + "월")
                .rateText(checked == 0 ? "-" : Math.round(hit * 100.0 / checked) + "%")
                .checkedCount(checked).hit(hit).soSo(soSo).miss(miss)
                .hasChecked(checked > 0)
                .build();
    }

    // ===== 화면 조각 =====

    private RecordItemView tarotItem(TarotDraw d, LocalDate today) {
        HitResult r = d.getHitResult();
        boolean canCheck = d.canCheck(today);
        String[] text = TarotService.splitHeadline(d.getCard().meaning(d.isReversed()));
        return RecordItemView.builder()
                .tarot(true).gunghap(false).group(false)
                .drawId(d.getId())
                .roman(d.getCard().getRoman())
                .name(d.getCard().getName())
                .orientation(d.isReversed() ? "역방향" : "정방향")
                .reversed(d.isReversed())
                .orientationColor(d.isReversed() ? "#A5533A" : "#7A5F45")
                .headline(text[0])
                .waiting(!canCheck)
                .checkable(canCheck && r == null)
                .checked(canCheck && r != null)
                .prompt(d.getDrawDate().equals(today.minusDays(1)) ? "어제 카드, 맞았나요?" : "이 카드, 맞았나요?")
                .resultLabel(r == null ? "" : r.getLabel())
                .resultStyle(r == null ? "" : PILL_STYLE.get(r))
                .hitPressed(r == HitResult.HIT)
                .soSoPressed(r == HitResult.SO_SO)
                .missPressed(r == HitResult.MISS)
                .build();
    }

    private RecordItemView gunghapItem(Gunghap g) {
        return RecordItemView.builder()
                .tarot(false).gunghap(true).group(false)
                .gunghapId(g.getId())
                .relationLabel(g.getRelation().getLabel())
                .partnerName(g.getPartnerName())
                .totalScore(g.getTotalScore())
                .summary(interpretationService.text(InterpretationCategory.GUNGHAP_SUMMARY,
                        GunghapViewFactory.summaryCode(g.getTotalScore())))
                .build();
    }

    private RecordItemView groupItem(GroupRecord r) {
        return RecordItemView.builder()
                .tarot(false).gunghap(false).group(true)
                .groupRecordId(r.getId())
                .groupId(r.getGroup().getId())
                .groupName(r.getGroup().getName())
                .averageScore(r.getAverageScore())
                .memberCount(r.getMemberCount())
                .summary(interpretationService.text(InterpretationCategory.GROUP_SUMMARY,
                        GunghapViewFactory.summaryCode(r.getAverageScore())))
                .build();
    }

    private List<RecordsPageView.DateGroup> groupByDate(List<Entry> entries, LocalDate today) {
        Map<LocalDate, List<RecordItemView>> byDate = new LinkedHashMap<>();
        for (Entry e : entries) {
            byDate.computeIfAbsent(e.date(), k -> new ArrayList<>()).add(e.view());
        }
        List<RecordsPageView.DateGroup> groups = new ArrayList<>();
        byDate.forEach((date, items) -> groups.add(new RecordsPageView.DateGroup(
                date.getMonthValue() + "월 " + date.getDayOfMonth() + "일" + (date.equals(today) ? " · 오늘" : ""), items)));
        return groups;
    }

    private static List<RecordsPageView.MonthCard> monthCards(List<TarotDraw> draws) {
        List<RecordsPageView.MonthCard> cards = new ArrayList<>();
        for (TarotDraw d : draws) {
            cards.add(new RecordsPageView.MonthCard(d.getId(),
                    d.getCard().getName() + (d.isReversed() ? " (역)" : ""),
                    d.getHitResult() == null ? "" : "border-bottom: 4px solid " + BAND_COLOR.get(d.getHitResult())));
        }
        return cards;
    }

    private static String emptyMessage(String type) {
        return switch (type) {
            case "tarot" -> "이 달에 뽑은 타로가 없어요.";
            case "gunghap" -> "이 달에 기록에 저장한 궁합이 없어요. 궁합 결과에서 ‘기록에 저장’을 눌러 주세요.";
            case "group" -> "이 달에 기록에 저장한 그룹 궁합이 없어요. 그룹 화면에서 ‘기록에 저장’을 눌러 주세요.";
            case "unchecked" -> "체크를 기다리는 카드가 없어요.";
            default -> "이 달의 기록이 없어요.";
        };
    }

    private static List<Map<String, Object>> filters(String month, String selected) {
        String[][] defs = {{"all", "전체"}, {"tarot", "타로"}, {"gunghap", "궁합"}, {"group", "그룹 궁합"}, {"unchecked", "적중 미체크만"}};
        List<Map<String, Object>> list = new ArrayList<>();
        for (String[] d : defs) {
            list.add(Map.of("key", d[0], "label", d[1], "url", url(month, d[0], 1),
                    "selected", d[0].equals(selected), "dashed", d[0].equals("unchecked")));
        }
        return list;
    }

    /** 가장 오래된 기록이 있는 달 ~ 이번 달 (최근 달이 위) */
    private List<Map<String, Object>> monthOptions(Long memberId, YearMonth selected) {
        YearMonth now = YearMonth.now(clock);
        YearMonth oldest = now;
        Optional<TarotDraw> firstDraw = tarotDrawRepository.findFirstByMemberIdOrderByDrawDateAsc(memberId);
        if (firstDraw.isPresent()) oldest = min(oldest, YearMonth.from(firstDraw.get().getDrawDate()));
        Optional<Gunghap> firstGunghap = gunghapRepository.findFirstByMemberIdAndSavedToRecordsTrueOrderByCreatedAtAsc(memberId);
        if (firstGunghap.isPresent()) oldest = min(oldest, YearMonth.from(firstGunghap.get().getCreatedAt()));
        Optional<GroupRecord> firstGroup = groupRecordRepository.findFirstByMemberIdOrderBySavedAtAsc(memberId);
        if (firstGroup.isPresent()) oldest = min(oldest, YearMonth.from(firstGroup.get().getSavedAt()));
        oldest = min(oldest, selected);

        List<Map<String, Object>> options = new ArrayList<>();
        for (YearMonth m = max(now, selected); !m.isBefore(oldest); m = m.minusMonths(1)) {
            options.add(Map.of("value", m.format(MONTH_VALUE),
                    "label", m.getYear() + "년 " + m.getMonthValue() + "월",
                    "selected", m.equals(selected)));
        }
        return options;
    }

    private static List<Map<String, Object>> pages(String month, String type, int current, int total) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 1; i <= total; i++) {
            list.add(Map.of("number", i, "url", url(month, type, i), "current", i == current));
        }
        return list;
    }

    static String url(String month, String type, int page) {
        return "/records?month=" + month + "&type=" + type + "&page=" + page;
    }

    private static String shortDate(LocalDate d) {
        return d.getMonthValue() + "." + d.getDayOfMonth();
    }

    private static YearMonth min(YearMonth a, YearMonth b) {
        return a.isBefore(b) ? a : b;
    }

    private static YearMonth max(YearMonth a, YearMonth b) {
        return a.isAfter(b) ? a : b;
    }
}
