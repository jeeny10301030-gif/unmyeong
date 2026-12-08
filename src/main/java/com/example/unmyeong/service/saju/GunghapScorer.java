package com.example.unmyeong.service.saju;

import com.example.unmyeong.domain.saju.BranchRelation;
import com.example.unmyeong.domain.saju.DayMasterRelation;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Saju;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 궁합 점수 (100점 만점) = 일간 관계 40 + 오행 보완 30 + 일지 관계 30
 *
 *  - 일간 관계: 천간합 40 / 상생 34 / 같은 오행 28 / 상극 18  (DayMasterRelation)
 *  - 오행 보완: 기본 15, 한쪽에 없는 오행을 상대가 가지면 개당 +5, 둘 다 없는 오행은 개당 -5 (0~30)
 *  - 일지 관계: 육합 30 / 삼합 26 / 같은 지지 20 / 보통 18 / 충 8  (BranchRelation)
 *
 * 상태가 없는 계산이라 static 메서드로 둔다. "나"와 "상대"를 바꿔 넣어도 점수는 같다.
 */
public final class GunghapScorer {

    static final int OHAENG_BASE = 15;
    static final int OHAENG_STEP = 5;
    public static final int OHAENG_MAX = 30;

    private GunghapScorer() {
    }

    public static GunghapScore score(Saju me, Saju partner) {
        DayMasterRelation dayMaster = DayMasterRelation.of(me.dayMaster(), partner.dayMaster());
        BranchRelation branch = BranchRelation.of(me.day().branch(), partner.day().branch());

        Map<Ohaeng, Integer> mine = me.ohaengCounts();
        Map<Ohaeng, Integer> theirs = partner.ohaengCounts();
        List<Ohaeng> filledByPartner = new ArrayList<>();
        List<Ohaeng> filledByMe = new ArrayList<>();
        List<Ohaeng> bothMissing = new ArrayList<>();
        for (Ohaeng o : Ohaeng.values()) {
            boolean iHave = mine.get(o) > 0;
            boolean theyHave = theirs.get(o) > 0;
            if (!iHave && theyHave) filledByPartner.add(o);
            if (iHave && !theyHave) filledByMe.add(o);
            if (!iHave && !theyHave) bothMissing.add(o);
        }
        int ohaeng = OHAENG_BASE
                + OHAENG_STEP * (filledByPartner.size() + filledByMe.size())
                - OHAENG_STEP * bothMissing.size();
        ohaeng = Math.max(0, Math.min(OHAENG_MAX, ohaeng));

        return new GunghapScore(dayMaster, branch, List.copyOf(filledByPartner), List.copyOf(filledByMe),
                List.copyOf(bothMissing), ohaeng);
    }
}
