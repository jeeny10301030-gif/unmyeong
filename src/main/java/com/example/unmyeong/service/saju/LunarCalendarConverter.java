package com.example.unmyeong.service.saju;

import com.ibm.icu.util.Calendar;
import com.ibm.icu.util.DangiCalendar;
import com.ibm.icu.util.GregorianCalendar;
import com.ibm.icu.util.TimeZone;
import com.ibm.icu.util.ULocale;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 한국 음력 → 양력 변환 (ICU4J DangiCalendar 사용, 인터넷 연결 불필요).
 * 윤달은 입력받지 않기로 했으므로 항상 평달로 계산한다.
 */
@Component
public class LunarCalendarConverter {

    private static final TimeZone SEOUL = TimeZone.getTimeZone("Asia/Seoul");
    /** DangiCalendar의 EXTENDED_YEAR = 서기 연도 + 2333 (단기) */
    private static final int DANGI_OFFSET = 2333;

    /** 음력 날짜를 LocalDate에 담아 넘길 때 (가입 화면의 날짜 입력칸) */
    public LocalDate toSolar(LocalDate lunar) {
        return toSolar(lunar.getYear(), lunar.getMonthValue(), lunar.getDayOfMonth());
    }

    /**
     * 음력 연·월·일 → 양력.
     * 음력에는 2월 30일 같은 날도 있어서 LocalDate로는 담을 수 없는 경우가 있다 → 숫자로 받는 버전.
     * @throws InvalidLunarDateException 그런 음력 날짜가 없을 때
     */
    public LocalDate toSolar(int year, int month, int day) {
        if (month < 1 || month > 12 || day < 1 || day > 30) {
            throw new InvalidLunarDateException();
        }
        DangiCalendar dangi = new DangiCalendar(SEOUL, ULocale.KOREA);
        dangi.clear();
        dangi.set(Calendar.EXTENDED_YEAR, year + DANGI_OFFSET);
        dangi.set(Calendar.MONTH, month - 1);
        dangi.set(Calendar.IS_LEAP_MONTH, 0);
        dangi.set(Calendar.DAY_OF_MONTH, day);
        dangi.set(Calendar.HOUR_OF_DAY, 12); // 날짜 경계 문제를 피하려고 정오 기준

        long millis = dangi.getTimeInMillis();

        // 없는 날짜(예: 작은달 30일)는 다음 달로 넘어가 버리므로, 되돌려 읽어서 같은지 확인한다
        if (dangi.get(Calendar.EXTENDED_YEAR) != year + DANGI_OFFSET
                || dangi.get(Calendar.MONTH) != month - 1
                || dangi.get(Calendar.IS_LEAP_MONTH) != 0
                || dangi.get(Calendar.DAY_OF_MONTH) != day) {
            throw new InvalidLunarDateException();
        }

        GregorianCalendar solar = new GregorianCalendar(SEOUL);
        solar.setTimeInMillis(millis);
        return LocalDate.of(solar.get(Calendar.YEAR), solar.get(Calendar.MONTH) + 1, solar.get(Calendar.DAY_OF_MONTH));
    }
}
