package com.example.unmyeong.service.saju;

import com.example.unmyeong.domain.saju.BranchRelation;
import com.example.unmyeong.domain.saju.DayMasterRelation;
import com.example.unmyeong.domain.saju.Ohaeng;

import java.util.List;

/**
 * 궁합 점수 계산 결과 (GunghapScorer가 만든다)
 *
 * @param filledByPartner 나에게 없는데 상대에게 있는 오행
 * @param filledByMe      상대에게 없는데 나에게 있는 오행
 * @param bothMissing     둘 다 없는 오행
 */
public record GunghapScore(
        DayMasterRelation dayMasterRelation,
        BranchRelation branchRelation,
        List<Ohaeng> filledByPartner,
        List<Ohaeng> filledByMe,
        List<Ohaeng> bothMissing,
        int ohaengScore) {

    public int dayMasterScore() {
        return dayMasterRelation.getScore();
    }

    public int branchScore() {
        return branchRelation.getScore();
    }

    public int total() {
        return dayMasterScore() + ohaengScore + branchScore();
    }
}
