package com.example.unmyeong.service;

import com.example.unmyeong.domain.InterpretationCategory;
import com.example.unmyeong.domain.saju.BranchRelation;
import com.example.unmyeong.domain.saju.Cheongan;
import com.example.unmyeong.domain.saju.DayMasterRelation;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.dto.GunghapResultView;
import com.example.unmyeong.dto.OhaengBarView;
import com.example.unmyeong.service.saju.GunghapScore;
import com.example.unmyeong.service.saju.GunghapScorer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 궁합 결과 화면 값 만들기.
 * 1:1 궁합(나 × 상대)과 그룹 멤버 쌍(A × B)이 같은 결과 화면(layout/gunghap-result)을 쓴다.
 */
@Component
@RequiredArgsConstructor
public class GunghapViewFactory {

    private final InterpretationService interpretationService;

    /** 결과 화면에서 두 사람을 부르는 말 */
    public record Side(String label, String legend) {
        /** 1:1 궁합의 "나" */
        public static Side me() { return new Side("나", "나"); }
        /** 1:1 궁합의 상대: 문장에서는 "상대", 범례에서는 "상대 (김철수)" */
        public static Side partner(String name) { return new Side("상대", "상대 (" + name + ")"); }
        /** 그룹 멤버: 문장과 범례 모두 이름 */
        public static Side named(String name) { return new Side(name, name); }
    }

    /**
     * @param id      궁합 id (1:1 궁합이면 결과 주소·저장 버튼에 쓰고, 그룹 쌍이면 null)
     * @param scores  저장된 점수 {일간, 오행 보완, 일지}
     * @param actions true면 "기록에 저장 / 결과 링크 복사" 버튼을 보여 준다 (1:1 궁합)
     */
    public GunghapResultView build(Long id, String title, Side left, Side right, Saju leftSaju, Saju rightSaju,
                                   int[] scores, boolean saved, boolean actions) {
        // 관계 종류·보완 목록을 다시 구한다 (점수는 저장값을 그대로 쓴다)
        GunghapScore score = GunghapScorer.score(leftSaju, rightSaju);
        int total = scores[0] + scores[1] + scores[2];

        return GunghapResultView.builder()
                .id(id)
                .title(title)
                .totalScore(total)
                .summary(interpretationService.text(InterpretationCategory.GUNGHAP_SUMMARY, summaryCode(total)))
                .dayMasterLine("일간 " + stemText(leftSaju.dayMaster()) + " × " + stemText(rightSaju.dayMaster()) + " · "
                        + interpretationService.text(InterpretationCategory.GUNGHAP_DAY_MASTER, score.dayMasterRelation().name()))
                .scoreBreakdown("일간 관계 " + scores[0] + "/" + DayMasterRelation.MAX_SCORE
                        + " (" + score.dayMasterRelation().getLabel() + ")"
                        + " · 오행 보완 " + scores[1] + "/" + GunghapScorer.OHAENG_MAX
                        + " · 일지 관계 " + scores[2] + "/" + BranchRelation.MAX_SCORE
                        + " (" + leftSaju.day().branch().getHanja() + rightSaju.day().branch().getHanja()
                        + " " + score.branchRelation().getLabel() + ")")
                .leftLegend(left.legend())
                .rightLegend(right.legend())
                .ohaengBars(ohaengBars(leftSaju, rightSaju))
                .complementText(complementText(score, left.label(), right.label()))
                .trait(interpretationService.text(InterpretationCategory.GUNGHAP_TRAIT, score.dayMasterRelation().name()))
                .flow(interpretationService.text(InterpretationCategory.GUNGHAP_FLOW, score.branchRelation().name()))
                .caution(interpretationService.text(InterpretationCategory.GUNGHAP_CAUTION, cautionCode(score)))
                .saved(saved)
                .actions(actions)
                .build();
    }

    // ===== 해석 문장 고르기 =====

    /** 한 줄 총평 구간: 80 이상 HIGH, 65 이상 GOOD, 50 이상 MID, 그 아래 LOW */
    public static String summaryCode(int total) {
        if (total >= 80) return "HIGH";
        if (total >= 65) return "GOOD";
        if (total >= 50) return "MID";
        return "LOW";
    }

    /** 조심할 점: 가장 부딪히기 쉬운 요소 하나 (일지 충 → 일간 상극 → 둘 다 없는 오행 → 없음) */
    static String cautionCode(GunghapScore score) {
        if (score.branchRelation() == BranchRelation.CHUNG) return "CHUNG";
        if (score.dayMasterRelation() == DayMasterRelation.GEUK) return "GEUK";
        if (!score.bothMissing().isEmpty()) return "BOTH_MISSING";
        return "NONE";
    }

    /**
     * 오행 보완 문장 (사실을 그대로 적는 문장이라 코드에서 만든다)
     * left/right 가 "나"/"상대"면 "내게 없는 … 상대가", 이름이면 "철수에게 없는 … 영희가"
     */
    static String complementText(GunghapScore score, String left, String right) {
        String leftLacks = left.equals("나") ? "내게" : left + "에게";
        String rightLacks = right + "에게";
        String leftDoes = left.equals("나") ? "내가" : KoreanText.withJosa(left, "이", "가");
        String rightDoes = KoreanText.withJosa(right, "이", "가");

        String text;
        if (!score.filledByPartner().isEmpty() && !score.filledByMe().isEmpty()) {
            text = leftLacks + " 없는 " + names(score.filledByPartner()) + " 기운을 " + rightDoes + ", "
                    + rightLacks + " 없는 " + names(score.filledByMe()) + " 기운을 " + leftDoes + " 채워 주는 구조입니다.";
        } else if (!score.filledByPartner().isEmpty()) {
            text = leftLacks + " 없는 " + names(score.filledByPartner()) + " 기운을 " + rightDoes + " 채워 주는 구조입니다.";
        } else if (!score.filledByMe().isEmpty()) {
            text = rightLacks + " 없는 " + names(score.filledByMe()) + " 기운을 " + leftDoes + " 채워 주는 구조입니다.";
        } else {
            text = "한쪽에만 비어 있는 오행이 없어, 서로 채워 주기보다 나란히 걷는 구조입니다.";
        }
        if (!score.bothMissing().isEmpty()) {
            text += " 다만 두 사람 모두 " + names(score.bothMissing()) + " 기운이 없어요.";
        }
        return text;
    }

    private static String names(List<Ohaeng> list) {
        return String.join("·", list.stream().map(o -> o.getKorean() + "(" + o.getHanja() + ")").toList());
    }

    // ===== 화면 조각 =====

    private static List<OhaengBarView> ohaengBars(Saju left, Saju right) {
        Map<Ohaeng, Integer> a = left.ohaengCounts();
        Map<Ohaeng, Integer> b = right.ohaengCounts();
        int max = 1;
        for (Ohaeng o : Ohaeng.values()) max = Math.max(max, Math.max(a.get(o), b.get(o)));

        List<OhaengBarView> bars = new ArrayList<>();
        for (Ohaeng o : Ohaeng.values()) {
            bars.add(new OhaengBarView(o.getKorean() + " " + o.getHanja(), a.get(o), b.get(o),
                    height(a.get(o), max), height(b.get(o), max)));
        }
        return bars;
    }

    /** 0개는 디자인처럼 바닥에 2px 선만 */
    private static String height(int count, int max) {
        return count == 0 ? "2px" : (count * 100 / max) + "%";
    }

    /** 무토(戊土) */
    public static String stemText(Cheongan c) {
        return shortStem(c) + "(" + c.getHanja() + c.getOhaeng().getHanja() + ")";
    }

    /** 무토 */
    public static String shortStem(Cheongan c) {
        return c.getKorean() + c.getOhaeng().getKorean();
    }
}
