package com.example.unmyeong.service.saju;

import com.example.unmyeong.domain.saju.IljinRelation;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SajuReaderTest {

    /** 메인 시안 예시: 甲子 丙寅 戊辰 (목2 화1 토2 금0 수1), 일간 戊(토) */
    private final Saju sample = new Saju(p("甲子"), p("丙寅"), p("戊辰"), null);

    @Test
    void 비어_있는_오행() {
        assertThat(SajuReader.missing(sample)).containsExactly(Ohaeng.METAL);
    }

    @Test
    void 강한_오행은_3개_이상일_때만() {
        assertThat(SajuReader.strongest(sample)).isEmpty(); // 최대 2개

        Saju woodHeavy = new Saju(p("甲寅"), p("乙卯"), p("戊辰"), null); // 목 4
        assertThat(SajuReader.strongest(woodHeavy)).contains(Ohaeng.WOOD);
    }

    @Test
    void 오늘_일진이_빈_오행을_채우면_그_오행() {
        assertThat(SajuReader.filledByToday(sample, p("庚午"))).contains(Ohaeng.METAL); // 천간 庚 = 금
        assertThat(SajuReader.filledByToday(sample, p("丙申"))).contains(Ohaeng.METAL); // 지지 申 = 금
        assertThat(SajuReader.filledByToday(sample, p("甲子"))).isEmpty();
    }

    @Test
    void 일진과_일간의_관계() {
        // 내 일간 戊(토) 기준
        assertThat(SajuReader.relation(sample, p("己巳"))).isEqualTo(IljinRelation.SAME);     // 토
        assertThat(SajuReader.relation(sample, p("丙子"))).isEqualTo(IljinRelation.RESOURCE); // 화생토
        assertThat(SajuReader.relation(sample, p("庚子"))).isEqualTo(IljinRelation.OUTPUT);   // 토생금
        assertThat(SajuReader.relation(sample, p("壬子"))).isEqualTo(IljinRelation.WEALTH);   // 토극수
        assertThat(SajuReader.relation(sample, p("甲子"))).isEqualTo(IljinRelation.OFFICER);  // 목극토
    }

    private static Pillar p(String hanja) {
        return Pillar.fromHanja(hanja);
    }
}
