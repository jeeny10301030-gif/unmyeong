package com.example.unmyeong.service.saju;

import java.time.Duration;
import java.time.Instant;

/**
 * 태양의 겉보기 황경(지구에서 본 태양의 위치, 0~360도) 계산.
 * 24절기는 태양이 황경 15도마다 지나는 순간이다. 예) 입춘 315도, 경칩 345도, 청명 15도 …
 *
 * 공식: Jean Meeus, "Astronomical Algorithms" 25장 저정밀 식 (오차 약 0.01도 ≈ 15분).
 * 사주 입력은 2시간 단위 시진이므로 이 정도 정밀도면 충분하다.
 */
public final class SunLongitude {

    private SunLongitude() {
    }

    /** 주어진 순간의 태양 겉보기 황경 (0 이상 360 미만, 단위: 도) */
    public static double at(Instant instant) {
        // 율리우스일(JD): 1970-01-01 00:00 UTC = 2440587.5
        double jd = instant.toEpochMilli() / 86_400_000.0 + 2_440_587.5;
        // J2000.0 기준 율리우스 세기
        double t = (jd - 2_451_545.0) / 36_525.0;

        double l0 = 280.46646 + 36_000.76983 * t + 0.0003032 * t * t;       // 평균 황경
        double m = Math.toRadians(357.52911 + 35_999.05029 * t - 0.0001537 * t * t); // 평균 근점이각
        double c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * Math.sin(m)
                + (0.019993 - 0.000101 * t) * Math.sin(2 * m)
                + 0.000289 * Math.sin(3 * m);                                 // 중심차
        double trueLongitude = l0 + c;
        double omega = Math.toRadians(125.04 - 1_934.136 * t);
        double apparent = trueLongitude - 0.00569 - 0.00478 * Math.sin(omega); // 장동·광행차 보정

        return normalize(apparent);
    }

    /**
     * 태양이 target 황경에 도달하는 순간을 찾는다 (searchFrom 이후 가장 가까운 순간).
     * 예) 2024년 입춘: findTime(315, 2024-01-25) → 2024-02-04 17:27 KST 근처
     */
    public static Instant findTime(double target, Instant searchFrom) {
        // 태양은 하루에 약 1도 움직인다. 먼저 하루 단위로 지나간 날을 찾고, 그 안에서 반씩 좁힌다.
        Instant lo = searchFrom;
        Instant hi = lo.plus(Duration.ofDays(1));
        int guard = 0;
        while (!passes(target, lo, hi)) {
            lo = hi;
            hi = hi.plus(Duration.ofDays(1));
            if (++guard > 400) throw new IllegalStateException("1년 안에 해당 황경을 찾지 못했습니다: " + target);
        }
        while (Duration.between(lo, hi).getSeconds() > 1) {
            Instant mid = lo.plus(Duration.between(lo, hi).dividedBy(2));
            if (passes(target, lo, mid)) hi = mid; else lo = mid;
        }
        return lo;
    }

    /** lo~hi 사이에 태양이 target 황경을 지나가는가 */
    private static boolean passes(double target, Instant lo, Instant hi) {
        double a = normalize(at(lo) - target);
        double b = normalize(at(hi) - target);
        // target 직전이면 a가 360 근처, 지난 뒤면 b가 0 근처
        return a > 180 && b < 180;
    }

    static double normalize(double degrees) {
        double d = degrees % 360.0;
        return d < 0 ? d + 360.0 : d;
    }
}
