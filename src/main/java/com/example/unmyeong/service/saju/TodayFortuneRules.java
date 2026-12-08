package com.example.unmyeong.service.saju;

import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.saju.BranchRelation;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.domain.saju.SipSeong;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 오늘의 운세 규칙 (점수·행운 요소). 문장은 data.sql 의 TODAY_* 해석 문장.
 *
 *  1. 오늘 일진 천간이 나(일간)에게 어떤 십성인지 → 영역(총운·애정·금전·학업)별 기본 별점
 *  2. 오늘 일진 지지와 내 일지의 관계 → 보정 (육합 +1 총운·애정 / 삼합 +1 총운 / 충 −1 전부)
 *  3. 전통 해석: 남성은 재성, 여성은 관성을 이성(인연)의 별로 본다 → 그날 애정 +1
 *  4. 별점은 1~5개로 자른다
 *  5. 행운 요소: 내 원국에서 가장 약한 오행을 채워 주는 색·숫자·방향 (오방색·하도수 전통)
 *     가장 약한 오행이 여러 개면 날마다 돌아가며 고르고, 숫자는 두 개 중 날짜 홀짝으로 고른다
 *
 * 상태가 없는 계산이라 static 으로 둔다 (테스트에서 날짜를 마음대로 넣을 수 있게).
 */
public final class TodayFortuneRules {

    /** 운세 영역 (data.sql 의 category 와 짝) */
    public enum Area {
        TOTAL("총운"), LOVE("애정"), MONEY("금전"), STUDY("학업");

        private final String label;

        Area(String label) { this.label = label; }

        public String getLabel() { return label; }
    }

    /** 십성별 기본 별점 {총운, 애정, 금전, 학업} */
    private static final Map<SipSeong, int[]> BASE = new EnumMap<>(Map.of(
            SipSeong.BIGYEON, new int[]{3, 3, 2, 3},   // 같은 힘: 자신감, 대신 돈은 나가기 쉬움
            SipSeong.GEOPJAE, new int[]{3, 2, 1, 3},   // 경쟁·나눔: 지출 조심
            SipSeong.SIKSIN, new int[]{4, 4, 3, 4},    // 여유·표현: 고르게 좋음
            SipSeong.SANGGWAN, new int[]{3, 4, 3, 2},  // 매력 발산, 대신 규칙과 부딪힘
            SipSeong.PYEONJAE, new int[]{4, 4, 5, 2},  // 활동·기회: 돈과 만남
            SipSeong.JEONGJAE, new int[]{4, 3, 5, 3},  // 성실·관리: 꾸준한 재물
            SipSeong.PYEONGWAN, new int[]{2, 3, 2, 4}, // 압박·도전: 긴장감은 공부에 도움
            SipSeong.JEONGGWAN, new int[]{4, 4, 3, 5}, // 규칙·평가: 시험·발표에 좋음
            SipSeong.PYEONIN, new int[]{3, 2, 2, 4},   // 직관·연구: 혼자 파고들기
            SipSeong.JEONGIN, new int[]{4, 3, 3, 5})); // 지원·배움: 공부 최고

    /** 오방색 */
    private static final Map<Ohaeng, String[]> COLOR = Map.of(
            Ohaeng.WOOD, new String[]{"초록", "#5D866C"},
            Ohaeng.FIRE, new String[]{"빨강", "#A5533A"},
            Ohaeng.EARTH, new String[]{"노랑", "#C9A227"},
            Ohaeng.METAL, new String[]{"흰색", "#F5F5F0"},
            Ohaeng.WATER, new String[]{"남색", "#4F6E8C"});
    /** 하도수 */
    private static final Map<Ohaeng, int[]> NUMBER = Map.of(
            Ohaeng.WOOD, new int[]{3, 8}, Ohaeng.FIRE, new int[]{2, 7}, Ohaeng.EARTH, new int[]{5, 10},
            Ohaeng.METAL, new int[]{4, 9}, Ohaeng.WATER, new int[]{1, 6});
    private static final Map<Ohaeng, String> DIRECTION = Map.of(
            Ohaeng.WOOD, "동쪽", Ohaeng.FIRE, "남쪽", Ohaeng.EARTH, "가운데", Ohaeng.METAL, "서쪽", Ohaeng.WATER, "북쪽");

    private TodayFortuneRules() {
    }

    /** 오늘 일진 천간 → 나에게 어떤 십성 */
    public static SipSeong todaySipSeong(Saju saju, Pillar today) {
        return SipSeong.of(saju.dayMaster(), today.stem());
    }

    /** 오늘 일진 지지와 내 일지의 관계 */
    public static BranchRelation todayBranch(Saju saju, Pillar today) {
        return BranchRelation.of(today.branch(), saju.day().branch());
    }

    /** 영역별 별점 (1~5) */
    public static int stars(Area area, SipSeong sip, BranchRelation branch, Gender gender) {
        int score = BASE.get(sip)[area.ordinal()];
        switch (branch) {
            case YUKHAP -> { if (area == Area.TOTAL || area == Area.LOVE) score++; }
            case SAMHAP -> { if (area == Area.TOTAL) score++; }
            case CHUNG -> score--;
            default -> { }
        }
        if (area == Area.LOVE && isPartnerStar(sip, gender)) score++;
        return Math.max(1, Math.min(5, score));
    }

    /** 전통 해석의 "이성의 별": 남성 = 재성, 여성 = 관성 */
    public static boolean isPartnerStar(SipSeong sip, Gender gender) {
        return gender == Gender.MALE
                ? sip.getGroup().equals("재성")
                : sip.getGroup().equals("관성");
    }

    /** 행운 요소를 정할 오행: 원국에서 가장 약한 것 (여럿이면 날마다 돌아가며) */
    public static Ohaeng luckyOhaeng(Saju saju, LocalDate today) {
        Map<Ohaeng, Integer> counts = saju.ohaengCounts();
        int min = counts.values().stream().min(Comparator.naturalOrder()).orElse(0);
        List<Ohaeng> weakest = counts.entrySet().stream().filter(e -> e.getValue() == min).map(Map.Entry::getKey).toList();
        return weakest.get((int) Math.floorMod(today.toEpochDay(), (long) weakest.size()));
    }

    public static String colorName(Ohaeng o) { return COLOR.get(o)[0]; }

    public static String colorHex(Ohaeng o) { return COLOR.get(o)[1]; }

    /** 하도수 두 개 중 날짜 홀짝으로 */
    public static int number(Ohaeng o, LocalDate today) {
        return NUMBER.get(o)[(int) Math.floorMod(today.toEpochDay(), 2L)];
    }

    public static String direction(Ohaeng o) { return DIRECTION.get(o); }
}
