package com.example.unmyeong.service.saju;

import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.Sijin;
import com.example.unmyeong.domain.saju.Ohaeng;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 결과는 시중 만세력과 같은 값이어야 한다.
 * 새 예시를 추가할 때는 만세력 사이트에서 같은 생년월일시를 넣어 보고 비교한다.
 */
class SajuCalculatorTest {

    private final SajuCalculator calculator = new SajuCalculator(new LunarCalendarConverter());

    @Test
    void 일주_기준값() {
        assertThat(SajuCalculator.dayPillar(LocalDate.of(1900, 1, 1)).hanja()).isEqualTo("甲戌");
        assertThat(SajuCalculator.dayPillar(LocalDate.of(2000, 1, 1)).hanja()).isEqualTo("戊午");
        assertThat(SajuCalculator.dayPillar(LocalDate.of(2024, 1, 1)).hanja()).isEqualTo("甲子");
        // 1900년 이전 날짜도 음수 나머지 처리로 맞게 돈다 (1899-12-31 = 癸酉)
        assertThat(SajuCalculator.dayPillar(LocalDate.of(1899, 12, 31)).hanja()).isEqualTo("癸酉");
    }

    @Test
    void 양력_2000년_1월1일_시간모름() {
        Saju saju = calculator.calculate(LocalDate.of(2000, 1, 1), CalendarType.SOLAR, null);

        // 입춘 전이라 1999년(己卯), 대설~소한 사이라 子월
        assertPillars(saju, "己卯", "丙子", "戊午", null);
        assertThat(saju.letterCount()).isEqualTo(6);
    }

    @Test
    void 양력_2024년_1월1일_자시() {
        Saju saju = calculator.calculate(LocalDate.of(2024, 1, 1), CalendarType.SOLAR, Sijin.JA);

        // 甲일 자시 → 甲子시
        assertPillars(saju, "癸卯", "甲子", "甲子", "甲子");
    }

    @Test
    void 입춘날_입춘_전후로_년주와_월주가_바뀐다() {
        // 2024 입춘: 2월 4일 17:27
        Saju before = calculator.calculate(LocalDate.of(2024, 2, 4), CalendarType.SOLAR, Sijin.SA); // 10:30
        Saju after = calculator.calculate(LocalDate.of(2024, 2, 4), CalendarType.SOLAR, Sijin.YU);  // 18:30

        assertPillars(before, "癸卯", "乙丑", "戊戌", "丁巳");
        assertPillars(after, "甲辰", "丙寅", "戊戌", "辛酉");
    }

    @Test
    void 음력_2024년_1월1일은_양력_설날로_바꿔_계산() {
        Saju saju = calculator.calculate(LocalDate.of(2024, 1, 1), CalendarType.LUNAR, Sijin.O);

        // 양력 2024-02-10, 입춘 지남 → 甲辰년 丙寅월. 甲일 오시 → 庚午시
        assertPillars(saju, "甲辰", "丙寅", "甲辰", "庚午");
    }

    @Test
    void 무일_자시는_임자시() {
        assertThat(SajuCalculator.hourPillar(Pillar.fromHanja("戊辰").stem(), Sijin.JA).hanja()).isEqualTo("壬子");
        assertThat(SajuCalculator.hourPillar(Pillar.fromHanja("戊辰").stem(), Sijin.HAE).hanja()).isEqualTo("癸亥");
    }

    @Test
    void 오행_분포는_글자마다_하나씩_센다() {
        // 메인 화면 시안의 예시: 甲子 丙寅 戊辰, 시주 없음
        Saju saju = new Saju(Pillar.fromHanja("甲子"), Pillar.fromHanja("丙寅"), Pillar.fromHanja("戊辰"), null);

        Map<Ohaeng, Integer> counts = saju.ohaengCounts();

        assertThat(counts).containsEntry(Ohaeng.WOOD, 2).containsEntry(Ohaeng.FIRE, 1)
                .containsEntry(Ohaeng.EARTH, 2).containsEntry(Ohaeng.METAL, 0).containsEntry(Ohaeng.WATER, 1);
    }

    private void assertPillars(Saju saju, String year, String month, String day, String hour) {
        assertThat(saju.year().hanja()).as("년주").isEqualTo(year);
        assertThat(saju.month().hanja()).as("월주").isEqualTo(month);
        assertThat(saju.day().hanja()).as("일주").isEqualTo(day);
        if (hour == null) {
            assertThat(saju.hour()).as("시주").isNull();
        } else {
            assertThat(saju.hour().hanja()).as("시주").isEqualTo(hour);
        }
    }
}
