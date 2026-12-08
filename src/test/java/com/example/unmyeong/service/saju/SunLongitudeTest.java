package com.example.unmyeong.service.saju;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/** 절기 시각이 한국천문연구원 발표 시각과 15분 안으로 맞는지 */
class SunLongitudeTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    @Test
    void 입춘_2024는_2월4일_17시27분() {
        assertNear(315, "2024-01-25T00:00", "2024-02-04T17:27");
    }

    @Test
    void 입춘_2025는_2월3일_23시10분() {
        assertNear(315, "2025-01-25T00:00", "2025-02-03T23:10");
    }

    @Test
    void 동지_2024는_12월21일_18시21분() {
        assertNear(270, "2024-12-10T00:00", "2024-12-21T18:21");
    }

    private void assertNear(double longitude, String searchFrom, String expectedKst) {
        Instant from = ZonedDateTime.of(java.time.LocalDateTime.parse(searchFrom), SEOUL).toInstant();
        Instant expected = ZonedDateTime.of(java.time.LocalDateTime.parse(expectedKst), SEOUL).toInstant();

        Instant actual = SunLongitude.findTime(longitude, from);

        long diffMinutes = Math.abs(Duration.between(expected, actual).toMinutes());
        assertThat(diffMinutes)
                .as("계산 %s / 발표 %s", actual.atZone(SEOUL), expectedKst)
                .isLessThanOrEqualTo(15);
    }
}
