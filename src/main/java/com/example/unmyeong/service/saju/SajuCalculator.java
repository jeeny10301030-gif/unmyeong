package com.example.unmyeong.service.saju;

import com.example.unmyeong.domain.CalendarType;
import com.example.unmyeong.domain.Sijin;
import com.example.unmyeong.domain.saju.Cheongan;
import com.example.unmyeong.domain.saju.Jiji;
import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.Saju;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 생년월일시 → 사주 원국(년·월·일·시주) 계산.
 *
 * 계산 규칙
 *  1. 음력이면 먼저 양력으로 바꾼다 (윤달은 받지 않음 → 평달).
 *  2. 일주: 1900-01-01이 甲戌일(60갑자 10번)인 것을 기준으로 날짜 차이만큼 센다.
 *  3. 년주·월주: 절기 기준. 태어난 순간의 태양 황경으로 몇 번째 달인지 정한다.
 *     - 입춘(황경 315°)부터 새해, 寅월 시작. 이후 30°마다 卯, 辰 … 丑월.
 *     - 입춘 전에 태어나면 전년도 년주.
 *  4. 시주: 시진의 지지 + 일간으로 정한 천간.
 *
 * 태어난 순간을 정하는 법 (입력이 2시간 단위 시진이라 대표 시각을 쓴다)
 *  - 시진을 고르면 그 시진의 가운데 시각 (예: 진시 07:30~09:29 → 08:30)
 *  - 자시는 "입력한 날짜의 자시" = 그날 00:30 으로 본다. 날짜가 바뀌는 기준은 0시가 아니라
 *    자시 시작(23:30)이므로, 밤 23:30~24:00에 태어났다면 다음 날 날짜 + 자시로 입력해야 한다.
 *    (일주가 자시부터 바뀌는 방식 — 시중 만세력에서 가장 흔히 쓰는 방식)
 *  - 시간 모름이면 그날 12:00
 *  → 절기가 바뀌는 바로 그날, 그 시각 근처에 태어난 경우만 대표 시각 때문에 결과가 달라질 수 있다.
 */
@Component
@RequiredArgsConstructor
public class SajuCalculator {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    /** 일주 기준일: 1900-01-01 = 甲戌 (60갑자 순번 10) */
    private static final LocalDate DAY_BASE_DATE = LocalDate.of(1900, 1, 1);
    private static final int DAY_BASE_INDEX = 10;

    /** 입춘 = 태양 황경 315도 = 寅월 시작 */
    private static final double IPCHUN_LONGITUDE = 315.0;

    private final LunarCalendarConverter lunarCalendarConverter;

    /**
     * @param birthDate    입력한 생년월일 (calendarType이 음력이면 음력 날짜)
     * @param calendarType 양력/음력
     * @param birthTime    태어난 시. null이면 모름 → 시주 없음
     */
    public Saju calculate(LocalDate birthDate, CalendarType calendarType, Sijin birthTime) {
        return calculateFromSolar(toSolar(birthDate, calendarType), birthTime);
    }

    /**
     * 이미 양력으로 바꾼 날짜로 계산.
     * (음력 2월 30일처럼 LocalDate에 담을 수 없는 음력은 LunarCalendarConverter로 먼저 바꾼 뒤 이걸 부른다)
     */
    public Saju calculateFromSolar(LocalDate solarDate, Sijin birthTime) {
        ZonedDateTime moment = representativeMoment(solarDate, birthTime);

        Pillar day = dayPillar(solarDate);

        // 寅월=0, 卯월=1, … 丑월=11
        int monthOrder = monthOrder(moment);
        int sajuYear = solarDate.getYear();
        if (solarDate.getMonthValue() <= 2 && monthOrder >= 10) {
            sajuYear -= 1; // 1~2월인데 아직 子·丑월 = 입춘 전 → 전년도
        }
        Pillar year = yearPillar(sajuYear);
        Pillar month = monthPillar(year.stem(), monthOrder);
        Pillar hour = birthTime == null ? null : hourPillar(day.stem(), birthTime);

        return new Saju(year, month, day, hour);
    }

    /** 음력이면 양력으로. 사주는 양력(절기) 기준으로 계산한다 */
    public LocalDate toSolar(LocalDate birthDate, CalendarType calendarType) {
        return calendarType == CalendarType.LUNAR ? lunarCalendarConverter.toSolar(birthDate) : birthDate;
    }

    // ===== 각 기둥 =====

    /** 일주: 기준일에서 며칠 지났는지를 60으로 나눈 나머지 */
    static Pillar dayPillar(LocalDate solarDate) {
        long days = ChronoUnit.DAYS.between(DAY_BASE_DATE, solarDate);
        return Pillar.ofSexagenary((int) Math.floorMod(DAY_BASE_INDEX + days, 60L));
    }

    /** 년주: 1984년(甲子년)을 기준으로 60년 주기. 1984-4=1980 은 60의 배수라서 (연도-4) % 60 이 순번 */
    public static Pillar yearPillar(int sajuYear) {
        return Pillar.ofSexagenary(sajuYear - 4);
    }

    /**
     * 월주
     *  - 지지: 寅(2)부터 순서대로
     *  - 천간: 년간에 따라 寅월의 천간이 정해진다 (갑·기년 → 丙寅, 을·경년 → 戊寅, 병·신년 → 庚寅, 정·임년 → 壬寅, 무·계년 → 甲寅)
     *         = (년간 순번 × 2 + 2) 부터 한 달에 하나씩
     */
    static Pillar monthPillar(Cheongan yearStem, int monthOrder) {
        Cheongan stem = Cheongan.of(yearStem.ordinal() * 2 + 2 + monthOrder);
        Jiji branch = Jiji.of(monthOrder + 2);
        return new Pillar(stem, branch);
    }

    /**
     * 시주
     *  - 지지: 시진 그대로 (자시=子 … 해시=亥)
     *  - 천간: 일간에 따라 자시의 천간이 정해진다 (갑·기일 → 甲子, 을·경일 → 丙子, 병·신일 → 戊子, 정·임일 → 庚子, 무·계일 → 壬子)
     *         = (일간 순번 × 2) 부터 한 시진에 하나씩
     */
    static Pillar hourPillar(Cheongan dayStem, Sijin sijin) {
        int h = sijin.ordinal();
        return new Pillar(Cheongan.of(dayStem.ordinal() * 2 + h), Jiji.of(h));
    }

    /** 태양 황경 → 절기 달 순번 (寅월=0 … 丑월=11) */
    static int monthOrder(ZonedDateTime moment) {
        double longitude = SunLongitude.at(moment.toInstant());
        double fromIpchun = SunLongitude.normalize(longitude - IPCHUN_LONGITUDE);
        return (int) Math.floor(fromIpchun / 30.0);
    }

    /** 절기 판단에 쓰는 대표 시각 (클래스 설명 참고) */
    static ZonedDateTime representativeMoment(LocalDate solarDate, Sijin birthTime) {
        LocalTime time = birthTime == null
                ? LocalTime.NOON
                : LocalTime.of(0, 30).plusHours(2L * birthTime.ordinal()); // 자시 00:30, 축시 02:30 … 해시 22:30
        return ZonedDateTime.of(solarDate, time, SEOUL);
    }
}
