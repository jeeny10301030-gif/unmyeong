package com.example.unmyeong.domain.saju;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

/** 십성: 만세력에서 흔히 쓰는 기준표와 같은지 */
class SipSeongTest {

    @Test
    void 갑목_일간_기준_천간_10글자() {
        // 甲 일간: 甲비견 乙겁재 丙식신 丁상관 戊편재 己정재 庚편관 辛정관 壬편인 癸정인
        assertThat(Arrays.stream(Cheongan.values()).map(c -> SipSeong.of(Cheongan.GAP, c).getKorean()))
                .containsExactly("비견", "겁재", "식신", "상관", "편재", "정재", "편관", "정관", "편인", "정인");
    }

    @Test
    void 음의_일간이면_정과_편이_반대() {
        // 乙 일간: 乙비견 甲겁재 丁식신 丙상관 己편재 戊정재 辛편관 庚정관 癸편인 壬정인
        assertThat(SipSeong.of(Cheongan.EUL, Cheongan.EUL)).isEqualTo(SipSeong.BIGYEON);
        assertThat(SipSeong.of(Cheongan.EUL, Cheongan.GAP)).isEqualTo(SipSeong.GEOPJAE);
        assertThat(SipSeong.of(Cheongan.EUL, Cheongan.GYEONG)).isEqualTo(SipSeong.JEONGGWAN);
        assertThat(SipSeong.of(Cheongan.EUL, Cheongan.IM)).isEqualTo(SipSeong.JEONGIN);
    }

    @Test
    void 지지는_지장간_본기로_판단한다() {
        // 丙 일간에게 子(본기 癸, 음수) = 정관, 午(본기 丁, 음화) = 겁재, 巳(본기 丙) = 비견, 亥(본기 壬) = 편관
        assertThat(SipSeong.of(Cheongan.BYEONG, Jiji.JA)).isEqualTo(SipSeong.JEONGGWAN);
        assertThat(SipSeong.of(Cheongan.BYEONG, Jiji.O)).isEqualTo(SipSeong.GEOPJAE);
        assertThat(SipSeong.of(Cheongan.BYEONG, Jiji.SA)).isEqualTo(SipSeong.BIGYEON);
        assertThat(SipSeong.of(Cheongan.BYEONG, Jiji.HAE)).isEqualTo(SipSeong.PYEONGWAN);
        // 辰·戌 = 戊, 丑·未 = 己
        assertThat(SipSeong.of(Cheongan.GAP, Jiji.JIN)).isEqualTo(SipSeong.PYEONJAE);
        assertThat(SipSeong.of(Cheongan.GAP, Jiji.MI)).isEqualTo(SipSeong.JEONGJAE);
    }

    @Test
    void 예시_사주_甲申_壬申_丙寅_甲午() {
        Cheongan me = Cheongan.BYEONG;
        assertThat(SipSeong.of(me, Cheongan.GAP)).isEqualTo(SipSeong.PYEONIN);   // 년간
        assertThat(SipSeong.of(me, Jiji.SIN)).isEqualTo(SipSeong.PYEONJAE);      // 년지·월지
        assertThat(SipSeong.of(me, Cheongan.IM)).isEqualTo(SipSeong.PYEONGWAN);  // 월간
        assertThat(SipSeong.of(me, Jiji.IN)).isEqualTo(SipSeong.PYEONIN);        // 일지
        assertThat(SipSeong.of(me, Jiji.O)).isEqualTo(SipSeong.GEOPJAE);         // 시지
    }

    @Test
    void 열두_지지_모두_본기가_있다() {
        for (Jiji j : Jiji.values()) {
            assertThat(j.mainStem().getOhaeng()).as(j.getHanja()).isEqualTo(j.getOhaeng());
        }
    }
}
