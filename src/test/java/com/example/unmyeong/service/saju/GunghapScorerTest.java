package com.example.unmyeong.service.saju;

import com.example.unmyeong.domain.saju.BranchRelation;
import com.example.unmyeong.domain.saju.Cheongan;
import com.example.unmyeong.domain.saju.DayMasterRelation;
import com.example.unmyeong.domain.saju.Jiji;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GunghapScorerTest {

    @Test
    void 일간_관계() {
        assertThat(DayMasterRelation.of(Cheongan.MU, Cheongan.GYE)).isEqualTo(DayMasterRelation.HAP);    // 戊癸 합 (토극수보다 합 우선)
        assertThat(DayMasterRelation.of(Cheongan.GAP, Cheongan.GI)).isEqualTo(DayMasterRelation.HAP);    // 甲己 합
        assertThat(DayMasterRelation.of(Cheongan.GAP, Cheongan.BYEONG)).isEqualTo(DayMasterRelation.SAENG); // 목생화
        assertThat(DayMasterRelation.of(Cheongan.BYEONG, Cheongan.GAP)).isEqualTo(DayMasterRelation.SAENG); // 순서 바꿔도 같음
        assertThat(DayMasterRelation.of(Cheongan.GAP, Cheongan.EUL)).isEqualTo(DayMasterRelation.SAME);  // 둘 다 목
        assertThat(DayMasterRelation.of(Cheongan.GAP, Cheongan.MU)).isEqualTo(DayMasterRelation.GEUK);   // 목극토
    }

    @Test
    void 일지_관계() {
        assertThat(BranchRelation.of(Jiji.JA, Jiji.CHUK)).isEqualTo(BranchRelation.YUKHAP); // 子丑
        assertThat(BranchRelation.of(Jiji.IN, Jiji.HAE)).isEqualTo(BranchRelation.YUKHAP);  // 寅亥
        assertThat(BranchRelation.of(Jiji.O, Jiji.MI)).isEqualTo(BranchRelation.YUKHAP);    // 午未
        assertThat(BranchRelation.of(Jiji.JA, Jiji.O)).isEqualTo(BranchRelation.CHUNG);     // 子午
        assertThat(BranchRelation.of(Jiji.SA, Jiji.HAE)).isEqualTo(BranchRelation.CHUNG);   // 巳亥
        assertThat(BranchRelation.of(Jiji.SIN, Jiji.JIN)).isEqualTo(BranchRelation.SAMHAP); // 申子辰 무리
        assertThat(BranchRelation.of(Jiji.MYO, Jiji.MI)).isEqualTo(BranchRelation.SAMHAP);  // 亥卯未 무리
        assertThat(BranchRelation.of(Jiji.JIN, Jiji.JIN)).isEqualTo(BranchRelation.SAME);
        assertThat(BranchRelation.of(Jiji.JA, Jiji.IN)).isEqualTo(BranchRelation.NORMAL);
    }

    @Test
    void 열두_지지_모든_쌍에서_육합과_충은_각각_6쌍() {
        int yukhap = 0, chung = 0;
        for (Jiji a : Jiji.values()) {
            for (Jiji b : Jiji.values()) {
                if (a.ordinal() >= b.ordinal()) continue;
                if (BranchRelation.of(a, b) == BranchRelation.YUKHAP) yukhap++;
                if (BranchRelation.of(a, b) == BranchRelation.CHUNG) chung++;
            }
        }
        assertThat(yukhap).isEqualTo(6);
        assertThat(chung).isEqualTo(6);
    }

    @Test
    void 종합_점수_예시() {
        // 나: 甲子 丙寅 戊辰 (목2 화1 토2 금0 수1), 일간 戊, 일지 辰
        Saju me = new Saju(p("甲子"), p("丙寅"), p("戊辰"), null);
        // 상대: 庚申 乙酉 癸酉 (금4 목1 수1, 화0 토0), 일간 癸, 일지 酉
        Saju partner = new Saju(p("庚申"), p("乙酉"), p("癸酉"), null);

        GunghapScore score = GunghapScorer.score(me, partner);

        assertThat(score.dayMasterRelation()).isEqualTo(DayMasterRelation.HAP);   // 戊癸 → 40
        assertThat(score.branchRelation()).isEqualTo(BranchRelation.YUKHAP);      // 辰酉 → 30
        assertThat(score.filledByPartner()).containsExactly(Ohaeng.METAL);        // 내게 없는 금을 상대가
        assertThat(score.filledByMe()).containsExactly(Ohaeng.FIRE, Ohaeng.EARTH); // 상대에게 없는 화·토를 내가
        assertThat(score.bothMissing()).isEmpty();
        assertThat(score.ohaengScore()).isEqualTo(30);                            // 15 + 5×3 = 30
        assertThat(score.total()).isEqualTo(100);
    }

    @Test
    void 둘_다_없는_오행은_감점되고_0점_아래로_내려가지_않는다() {
        // 둘 다 목·수만 있음 → 화·토·금이 둘 다 없음: 15 - 5×3 = 0
        Saju a = new Saju(p("甲子"), p("乙亥"), p("甲子"), null);
        Saju b = new Saju(p("壬寅"), p("癸卯"), p("壬寅"), null);

        GunghapScore score = GunghapScorer.score(a, b);

        assertThat(score.bothMissing()).containsExactly(Ohaeng.FIRE, Ohaeng.EARTH, Ohaeng.METAL);
        assertThat(score.ohaengScore()).isZero();
    }

    @Test
    void 나와_상대를_바꿔도_점수는_같다() {
        Saju a = new Saju(p("甲子"), p("丙寅"), p("戊辰"), p("壬子"));
        Saju b = new Saju(p("庚午"), p("辛巳"), p("甲午"), null);

        assertThat(GunghapScorer.score(a, b).total()).isEqualTo(GunghapScorer.score(b, a).total());
    }

    private static Pillar p(String hanja) {
        return Pillar.fromHanja(hanja);
    }
}
