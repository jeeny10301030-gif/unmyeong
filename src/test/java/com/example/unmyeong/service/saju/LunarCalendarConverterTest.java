package com.example.unmyeong.service.saju;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LunarCalendarConverterTest {

    private final LunarCalendarConverter converter = new LunarCalendarConverter();

    @Test
    void 설날_추석_날짜가_맞는다() {
        assertThat(converter.toSolar(LocalDate.of(2024, 1, 1))).isEqualTo(LocalDate.of(2024, 2, 10));  // 2024 설날
        assertThat(converter.toSolar(LocalDate.of(2023, 8, 15))).isEqualTo(LocalDate.of(2023, 9, 29)); // 2023 추석
        assertThat(converter.toSolar(LocalDate.of(1990, 1, 1))).isEqualTo(LocalDate.of(1990, 1, 27));  // 1990 설날
    }

    @Test
    void 작은달의_30일은_없는_날짜() {
        // 음력은 29일 또는 30일인 달이 섞여 있다. 2024년 열두 달 중 29일까지인 달이 반드시 있다.
        int invalidCount = 0;
        for (int month = 1; month <= 12; month++) {
            try {
                converter.toSolar(2024, month, 30);
            } catch (InvalidLunarDateException e) {
                invalidCount++;
            }
            // 29일은 어느 달에나 있다
            converter.toSolar(2024, month, 29);
        }
        assertThat(invalidCount).isGreaterThan(0);
    }

    @Test
    void 음력_2월_30일처럼_양력에_없는_날짜도_변환된다() {
        // 2월 30일이 있는 해를 찾아 변환 (LocalDate로는 만들 수 없는 날짜)
        boolean found = false;
        for (int year = 2000; year <= 2030 && !found; year++) {
            try {
                LocalDate solar = converter.toSolar(year, 2, 30);
                assertThat(solar.getMonthValue()).isIn(3, 4);
                found = true;
            } catch (InvalidLunarDateException ignored) {
            }
        }
        assertThat(found).isTrue();
    }

    @Test
    void 없는_날짜는_예외() {
        // 위에서 찾은 작은달 하나를 골라 예외 메시지까지 확인
        for (int month = 1; month <= 12; month++) {
            int m = month;
            try {
                converter.toSolar(2024, m, 30);
            } catch (InvalidLunarDateException e) {
                assertThatThrownBy(() -> converter.toSolar(2024, m, 30))
                        .hasMessageContaining("음력에 없는 날짜");
                return;
            }
        }
    }
}
