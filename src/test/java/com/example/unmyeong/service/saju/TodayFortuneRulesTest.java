package com.example.unmyeong.service.saju;

import com.example.unmyeong.domain.Gender;
import com.example.unmyeong.domain.saju.BranchRelation;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.domain.saju.SipSeong;
import com.example.unmyeong.service.saju.TodayFortuneRules.Area;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/** 오늘의 운세 규칙: 별점 보정, 이성의 별, 행운 요소 */
class TodayFortuneRulesTest {

    /** 甲申 壬申 丙寅 甲午: 목3 화2 토0 금2 수1 → 가장 약한 오행 = 토 */
    private final Saju saju = new Saju(Pillar.fromHanja("甲申"), Pillar.fromHanja("壬申"),
            Pillar.fromHanja("丙寅"), Pillar.fromHanja("甲午"));

    @Test
    void 오늘_천간의_십성과_일지_관계() {
        Pillar today = Pillar.fromHanja("癸亥"); // 丙 일간에게 癸 = 정관, 亥 vs 寅 = 육합
        assertThat(TodayFortuneRules.todaySipSeong(saju, today)).isEqualTo(SipSeong.JEONGGWAN);
        assertThat(TodayFortuneRules.todayBranch(saju, today)).isEqualTo(BranchRelation.YUKHAP);
    }

    @Test
    void 기본_별점에_일지_관계로_보정하고_1에서_5로_자른다() {
        // 정관 기본 {4,4,3,5}
        assertThat(TodayFortuneRules.stars(Area.STUDY, SipSeong.JEONGGWAN, BranchRelation.NORMAL, Gender.MALE)).isEqualTo(5);
        assertThat(TodayFortuneRules.stars(Area.TOTAL, SipSeong.JEONGGWAN, BranchRelation.YUKHAP, Gender.MALE)).isEqualTo(5);
        assertThat(TodayFortuneRules.stars(Area.MONEY, SipSeong.JEONGGWAN, BranchRelation.CHUNG, Gender.MALE)).isEqualTo(2);
        // 겁재 금전 1 에서 충 -1 → 1 아래로 내려가지 않는다
        assertThat(TodayFortuneRules.stars(Area.MONEY, SipSeong.GEOPJAE, BranchRelation.CHUNG, Gender.MALE)).isEqualTo(1);
        // 정관 학업 5 에 삼합(+1 은 총운만) → 그대로 5
        assertThat(TodayFortuneRules.stars(Area.STUDY, SipSeong.JEONGGWAN, BranchRelation.SAMHAP, Gender.MALE)).isEqualTo(5);
    }

    @Test
    void 이성의_별은_남성은_재성_여성은_관성() {
        assertThat(TodayFortuneRules.isPartnerStar(SipSeong.JEONGJAE, Gender.MALE)).isTrue();
        assertThat(TodayFortuneRules.isPartnerStar(SipSeong.JEONGJAE, Gender.FEMALE)).isFalse();
        assertThat(TodayFortuneRules.isPartnerStar(SipSeong.PYEONGWAN, Gender.FEMALE)).isTrue();
        // 편관 애정 기본 3 → 여성은 +1
        assertThat(TodayFortuneRules.stars(Area.LOVE, SipSeong.PYEONGWAN, BranchRelation.NORMAL, Gender.FEMALE)).isEqualTo(4);
        assertThat(TodayFortuneRules.stars(Area.LOVE, SipSeong.PYEONGWAN, BranchRelation.NORMAL, Gender.MALE)).isEqualTo(3);
    }

    @Test
    void 행운_요소는_가장_약한_오행을_채우는_쪽() {
        LocalDate even = LocalDate.ofEpochDay(20000); // 짝수 날
        assertThat(TodayFortuneRules.luckyOhaeng(saju, even)).isEqualTo(Ohaeng.EARTH);
        assertThat(TodayFortuneRules.colorName(Ohaeng.EARTH)).isEqualTo("노랑");
        assertThat(TodayFortuneRules.direction(Ohaeng.EARTH)).isEqualTo("가운데");
        // 하도수 토 5·10 중 날짜 홀짝으로
        assertThat(TodayFortuneRules.number(Ohaeng.EARTH, even)).isEqualTo(5);
        assertThat(TodayFortuneRules.number(Ohaeng.EARTH, even.plusDays(1))).isEqualTo(10);
    }

    @Test
    void 가장_약한_오행이_여럿이면_날마다_돌아가며() {
        // 甲子 丙寅 戊辰 (시 모름): 목2 화1 토2 금0 수1 → 가장 약한 것은 금 하나
        Saju one = new Saju(Pillar.fromHanja("甲子"), Pillar.fromHanja("丙寅"), Pillar.fromHanja("戊辰"), null);
        assertThat(TodayFortuneRules.luckyOhaeng(one, LocalDate.ofEpochDay(1))).isEqualTo(Ohaeng.METAL);
        // 甲寅 丙午 辛酉 (시 모름): 목2 화2 토0 금2 수0 → 가장 약한 것이 토·수 둘 → 날마다 번갈아
        Saju two = new Saju(Pillar.fromHanja("甲寅"), Pillar.fromHanja("丙午"), Pillar.fromHanja("辛酉"), null);
        assertThat(TodayFortuneRules.luckyOhaeng(two, LocalDate.ofEpochDay(0))).isEqualTo(Ohaeng.EARTH);
        assertThat(TodayFortuneRules.luckyOhaeng(two, LocalDate.ofEpochDay(1))).isEqualTo(Ohaeng.WATER);
    }
}
