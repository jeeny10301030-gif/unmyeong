package com.example.unmyeong.service.fortune;

import com.example.unmyeong.domain.FortuneSection;
import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.Sijin;
import com.example.unmyeong.domain.saju.BranchRelation;
import com.example.unmyeong.domain.saju.Cheongan;
import com.example.unmyeong.domain.saju.IljinRelation;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.domain.saju.SipSeong;
import com.example.unmyeong.service.saju.SajuCalculator;
import com.example.unmyeong.service.saju.SajuReader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI 에게 보내는 글 만들기.
 *  - 지시문(system): 모든 항목·모든 회원이 같다
 *  - 사용자 메시지: 서버가 계산한 사주 사실 + 이번에 쓸 항목
 *
 * AI 가 사실을 지어내지 않도록 계산은 전부 우리 서버가 하고, AI 는 글만 쓴다.
 * 개인 정보는 최소한만 보낸다: 이름·이메일·생년월일 전체는 보내지 않고 출생 연도와 성별, 태어난 시진만.
 */
public final class FortunePrompt {

    /** "올해의 한마디" 줄 머리말 (총운 마지막 줄. FortuneText 가 이 말로 찾아서 따로 보여 준다) */
    public static final String HANMADI = "올해의 한마디";

    public static final String SYSTEM = """
            너는 한국 대학생들에게 사주를 풀어 주는 작가다. 재미와 자기 성찰을 위한 신년운세 콘텐츠를 쓴다.

            규칙
            - 아래 [사주 계산 결과]에 적힌 사실만 근거로 쓴다. 결과에 없는 사주 용어(신살, 용신, 대운 등)나 사실을 새로 지어내서 단정하지 않는다. 십성은 결과에 적힌 것만 쓴다.
            - 구체적인 월·날짜를 근거 없이 단정하지 않는다.
            - 건강·돈·시험 결과를 겁주거나 장담하는 표현은 쓰지 않는다.
            - 사주의 주인인 읽는 사람 한 명에게 말하듯 쓴다. '제 사주', '저는'처럼 글쓴이 자신의 사주인 것처럼 쓰거나 '여러분'처럼 여러 명에게 말하지 않는다.
            - 친근한 존댓말(~해요)로, 대학생 생활(시험 기간, 팀플, 동아리, 알바, 썸·연애, 인턴·취업 준비)에 빗대 구체적으로 쓴다.
            - 왜 그렇게 보는지 계산 결과의 어떤 부분 때문인지 한 번은 자연스럽게 밝힌다.
            - 신년운세는 총운·연애운·학업·시험운·취업·진로운·금전운·인간관계운을 각각 따로 쓴다. 이번에는 [이번에 쓸 항목] 하나만 쓰고, 다른 항목의 주제로 넘어가지 않는다.

            형식
            - 제목 없이 본문만 쓴다.
            - 2~3개 문단으로 나누고, 문단 사이는 빈 줄 하나로 띄운다.
            - 전체 400~600자.
            - 가장 중요한 표현 한두 곳만 **굵게** 표시한다. 그 밖의 마크다운(제목, 목록, 표, 구분선)은 쓰지 않는다.
            """;

    private FortunePrompt() {
    }

    /** 사용자 메시지 = 사주 계산 결과 + 이번에 쓸 항목 */
    public static String userMessage(String facts, FortuneSection section, int year) {
        String task = "\n[이번에 쓸 항목]\n" + section.title(year) + ": " + section.getFocus() + "\n";
        if (section == FortuneSection.TOTAL) {
            task += "본문 뒤에 빈 줄을 두고, 마지막 줄에 '" + HANMADI + ": '로 시작하는 한 문장으로 그해를 요약한다.\n";
        }
        return facts + task;
    }

    /** 서버가 계산한 사주 사실 (AI 는 이것만 근거로 쓴다) */
    public static String facts(Saju saju, Gender gender, int birthYear, Sijin birthTime, int year) {
        Pillar yearPillar = SajuCalculator.yearPillar(year);
        Cheongan me = saju.dayMaster();
        Map<Ohaeng, Integer> counts = saju.ohaengCounts();
        List<Ohaeng> missing = SajuReader.missing(saju);

        String countText = counts.entrySet().stream()
                .map(e -> name(e.getKey()) + " " + e.getValue())
                .collect(Collectors.joining(", "));
        String timeText = birthTime == null
                ? "모름 (시주 없이 6글자로 분석)"
                : birthTime.getLabel();
        int age = year - birthYear; // 그해 생일이 지나면 만 나이

        return """
                [사주 계산 결과]
                - 성별: %s / 출생 연도: %d년 (%d년에 만 %d~%d세) / 태어난 시: %s
                - 원국 (년·월·일·시): %s
                - 일간(나를 나타내는 글자): %s (%s의 %s)
                - 오행 분포 (%d글자): %s
                - 없는 오행: %s
                - 가장 강한 오행: %s
                - %d년 세운(그해의 기둥): %s — 오행 %s
                - %d년 세운 천간 %s 와 내 일간 %s 의 관계: %s
                - %d년 세운 지지 %s 와 내 일지 %s 의 관계: %s
                - %d년 세운이 원국에 없는 오행을 채워 주는가: %s
                - 원국 십성 (일간 기준, 지지는 지장간 본기 기준): %s
                - %d년 세운 십성: 천간 %s = %s, 지지 %s = %s
                """.formatted(
                gender == Gender.FEMALE ? "여" : "남", birthYear, year, age - 1, age, timeText,
                saju,
                me.getHanja(), me.isYang() ? "양" : "음", name(me.getOhaeng()),
                saju.letterCount(), countText,
                missing.isEmpty() ? "없음" : missing.stream().map(FortunePrompt::name).collect(Collectors.joining(", ")),
                SajuReader.strongest(saju).map(FortunePrompt::name).orElse("두드러진 오행 없음 (3글자 이상인 오행 없음)"),
                year, yearPillar, yearOhaeng(yearPillar),
                year, yearPillar.stem().getHanja(), me.getHanja(),
                relationText(IljinRelation.of(yearPillar.stem().getOhaeng(), me.getOhaeng())),
                year, yearPillar.branch().getHanja(), saju.day().branch().getHanja(),
                BranchRelation.of(yearPillar.branch(), saju.day().branch()).getLabel(),
                year, fills(saju, missing, yearPillar),
                sipSeongText(saju),
                year, yearPillar.stem().getHanja(), SipSeong.of(me, yearPillar.stem()).getKorean(),
                yearPillar.branch().getHanja(), SipSeong.of(me, yearPillar.branch()).getKorean());
    }

    /** "년주 甲(편인)·申(편재), 월주 …, 일주 丙(나)·寅(편인), 시주 …" */
    static String sipSeongText(Saju saju) {
        Cheongan me = saju.dayMaster();
        List<String> parts = new ArrayList<>();
        String[] labels = {"년주", "월주", "일주", "시주"};
        Pillar[] pillars = {saju.year(), saju.month(), saju.day(), saju.hour()};
        for (int i = 0; i < pillars.length; i++) {
            Pillar p = pillars[i];
            if (p == null) continue; // 시간 모름
            String stem = i == 2 ? "나" : SipSeong.of(me, p.stem()).getKorean();
            parts.add(labels[i] + " " + p.stem().getHanja() + "(" + stem + ")·" + p.branch().getHanja()
                    + "(" + SipSeong.of(me, p.branch()).getKorean() + ")");
        }
        return String.join(", ", parts);
    }

    /** 세운이 채워 주는 빈 오행 (없으면 빈 목록). 화면의 요약 칩에도 쓴다 */
    public static List<Ohaeng> filledByYear(Saju saju, Pillar yearPillar) {
        List<Ohaeng> missing = SajuReader.missing(saju);
        List<Ohaeng> filled = new ArrayList<>();
        if (missing.contains(yearPillar.stem().getOhaeng())) filled.add(yearPillar.stem().getOhaeng());
        if (missing.contains(yearPillar.branch().getOhaeng()) && !filled.contains(yearPillar.branch().getOhaeng())) {
            filled.add(yearPillar.branch().getOhaeng());
        }
        return filled;
    }

    /** 세운의 오행 ("화·토", 같으면 하나) */
    public static String yearOhaeng(Pillar p) {
        Ohaeng a = p.stem().getOhaeng();
        Ohaeng b = p.branch().getOhaeng();
        return a == b ? a.getKorean() : a.getKorean() + "·" + b.getKorean();
    }

    /** 세운 천간과 내 일간의 관계 (십성을 다섯 갈래로 묶은 설명) */
    public static String relationText(IljinRelation r) {
        return switch (r) {
            case SAME -> "같은 오행 (비견·겁재 계열: 나와 같은 기운)";
            case RESOURCE -> "그해가 나를 생해 줌 (인성 계열: 도움·배움)";
            case OUTPUT -> "내가 그해를 생해 줌 (식상 계열: 표현·결과물)";
            case WEALTH -> "내가 그해를 극함 (재성 계열: 성과·돈·현실)";
            case OFFICER -> "그해가 나를 극함 (관성 계열: 규칙·책임·평가)";
        };
    }

    private static String fills(Saju saju, List<Ohaeng> missing, Pillar yearPillar) {
        if (missing.isEmpty()) return "원국에 빈 오행이 없음";
        List<Ohaeng> filled = filledByYear(saju, yearPillar);
        return filled.isEmpty() ? "아니오"
                : "예 (" + filled.stream().map(Ohaeng::getKorean).collect(Collectors.joining("·")) + ")";
    }

    private static String name(Ohaeng o) {
        return o.getKorean() + "(" + o.getHanja() + ")";
    }
}
